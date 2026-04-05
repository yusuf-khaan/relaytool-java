package com.app.relayhook.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RazorpayService {

    private static final String RAZORPAY_API_BASE = "https://api.razorpay.com/v1";
    private static final Set<String> RECURRING_PERIODS = Set.of("DAY", "WEEK", "MONTH", "YEAR");

    private final ObjectMapper objectMapper;

    @Value("${razorpay.key.id:}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret:}")
    private String razorpayKeySecret;

    @Value("${razorpay.currency:INR}")
    private String defaultCurrency;

    @Value("${razorpay.webhook.secret:}")
    private String razorpayWebhookSecret;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    public Map<String, Object> getPublicConfig() {
        validateCredentials();
        return Map.of(
                "key", razorpayKeyId,
                "currency", defaultCurrency);
    }

    public Map<String, Object> createOrder(Map<String, Object> payload) {
        validateCredentials();

        long amount = extractAmount(payload.get("amount"));
        String currency = Optional.ofNullable(payload.get("currency"))
                .map(Object::toString)
                .filter(value -> !value.isBlank())
                .orElse(defaultCurrency);
        String receipt = Optional.ofNullable(payload.get("receipt"))
                .map(Object::toString)
                .filter(value -> !value.isBlank())
                .orElse("rcpt_" + System.currentTimeMillis());

        ObjectNode body = objectMapper.createObjectNode();
        body.put("amount", amount);
        body.put("currency", currency);
        body.put("receipt", receipt);
        body.put("payment_capture", 1);

        Object notes = payload.get("notes");
        if (notes != null) {
            JsonNode notesNode = objectMapper.valueToTree(notes);
            if (notesNode.isObject()) {
                body.set("notes", notesNode);
            }
        }

        JsonNode response = sendRequest("/orders", "POST", body.toString());
        return objectMapper.convertValue(response, new TypeReference<Map<String, Object>>() {
        });
    }

    public Map<String, Object> createPlan(Map<String, Object> payload) {
        validateCredentials();

        long amount = extractAmount(payload.get("amount"));
        String currency = Optional.ofNullable(payload.get("currency"))
                .map(Object::toString)
                .filter(value -> !value.isBlank())
                .orElse(defaultCurrency);
        String period = Optional.ofNullable(payload.get("period"))
                .map(Object::toString)
                .map(String::trim)
                .map(String::toUpperCase)
                .orElse("MONTH");
        String razorpayPeriod = mapToRazorpayPeriod(period);
        if (razorpayPeriod == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported recurring period for Razorpay plan");
        }

        ObjectNode item = objectMapper.createObjectNode();
        item.put("name", Optional.ofNullable(payload.get("name")).map(Object::toString).orElse("Relayhook Plan"));
        item.put("amount", amount);
        item.put("currency", currency);
        if (payload.get("description") != null) {
            item.put("description", payload.get("description").toString());
        }

        ObjectNode body = objectMapper.createObjectNode();
        body.put("period", razorpayPeriod);
        body.put("interval", extractInteger(payload.get("interval"), 1));
        body.set("item", item);
        if (payload.get("notes") != null) {
            JsonNode notesNode = objectMapper.valueToTree(payload.get("notes"));
            if (notesNode.isObject()) {
                body.set("notes", notesNode);
            }
        }

        JsonNode response = sendRequest("/plans", "POST", body.toString());
        return objectMapper.convertValue(response, new TypeReference<Map<String, Object>>() {
        });
    }

    public Map<String, Object> createSubscription(Map<String, Object> payload) {
        validateCredentials();

        String planId = required(stringValue(payload.get("plan_id")), "plan_id is required");
        ObjectNode body = objectMapper.createObjectNode();
        body.put("plan_id", planId);
        body.put("total_count", extractInteger(payload.get("total_count"), 12));
        body.put("quantity", extractInteger(payload.get("quantity"), 1));
        body.put("customer_notify", payload.get("customer_notify") == null
                || Boolean.parseBoolean(payload.get("customer_notify").toString()));

        Integer startAtEpoch = extractNullableInteger(payload.get("start_at"));
        if (startAtEpoch != null) {
            body.put("start_at", startAtEpoch);
        }

        Integer expireByEpoch = extractNullableInteger(payload.get("expire_by"));
        if (expireByEpoch != null) {
            body.put("expire_by", expireByEpoch);
        }

        if (payload.get("notes") != null) {
            JsonNode notesNode = objectMapper.valueToTree(payload.get("notes"));
            if (notesNode.isObject()) {
                body.set("notes", notesNode);
            }
        }

        if (payload.get("addons") != null) {
            JsonNode addonsNode = objectMapper.valueToTree(payload.get("addons"));
            if (addonsNode.isArray()) {
                body.set("addons", addonsNode);
            }
        }

        JsonNode response = sendRequest("/subscriptions", "POST", body.toString());
        return objectMapper.convertValue(response, new TypeReference<Map<String, Object>>() {
        });
    }

    public Map<String, Object> verifyPayment(Map<String, String> payload) {
        validateCredentials();

        String orderId = required(payload.get("razorpay_order_id"), "razorpay_order_id is required");
        String paymentId = required(payload.get("razorpay_payment_id"), "razorpay_payment_id is required");
        String signature = required(payload.get("razorpay_signature"), "razorpay_signature is required");

        String generatedSignature = generateSignature(orderId + "|" + paymentId, razorpayKeySecret);
        boolean isValid = generatedSignature.equals(signature);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("valid", isValid);
        response.put("message", isValid ? "Payment signature verified successfully" : "Invalid payment signature");
        response.put("orderId", orderId);
        response.put("paymentId", paymentId);
        return response;
    }

    public Map<String, Object> handleWebhook(String signature, String payload) {
        JsonNode event = validateAndParseWebhook(signature, payload);
        return buildWebhookResponse(event);
    }

    public Map<String, Object> buildWebhookResponse(JsonNode event) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("received", true);
        response.put("event", event.path("event").asText());
        response.put("payload", objectMapper.convertValue(event.path("payload"), new TypeReference<Map<String, Object>>() {
        }));
        response.put("containsPaymentEntity", !event.path("payload").path("payment").isMissingNode());
        response.put("containsOrderEntity", !event.path("payload").path("order").isMissingNode());
        return response;
    }

    public JsonNode validateAndParseWebhook(String signature, String payload) {
        if (payload == null || payload.isBlank()) {
            log.warn("Razorpay webhook rejected because payload is empty");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Webhook payload is required");
        }
        if (signature == null || signature.isBlank()) {
            log.warn("Razorpay webhook rejected because signature header is missing");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "X-Razorpay-Signature header is required");
        }
        if (razorpayWebhookSecret == null || razorpayWebhookSecret.isBlank()) {
            log.error("Razorpay webhook secret is not configured");
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Razorpay webhook secret is not configured");
        }

        String generatedSignature = generateSignature(payload, razorpayWebhookSecret);
        if (!generatedSignature.equals(signature)) {
            log.warn("Razorpay webhook signature mismatch. receivedPrefix={}, generatedPrefix={}",
                    signature.substring(0, Math.min(signature.length(), 10)),
                    generatedSignature.substring(0, Math.min(generatedSignature.length(), 10)));
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Razorpay webhook signature");
        }

        try {
            JsonNode event = objectMapper.readTree(payload);
            log.debug("Parsed Razorpay webhook event={}", event.path("event").asText("unknown"));
            return event;
        } catch (IOException ex) {
            log.error("Failed to parse Razorpay webhook payload", ex);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Razorpay webhook payload");
        }
    }

    public Map<String, Object> fetchPayment(String paymentId) {
        validateCredentials();
        if (paymentId == null || paymentId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "paymentId is required");
        }

        JsonNode response = sendRequest("/payments/" + paymentId, "GET", null);
        return objectMapper.convertValue(response, new TypeReference<Map<String, Object>>() {
        });
    }

    public Map<String, Object> fetchSubscription(String subscriptionId) {
        validateCredentials();
        if (subscriptionId == null || subscriptionId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subscriptionId is required");
        }

        JsonNode response = sendRequest("/subscriptions/" + subscriptionId, "GET", null);
        return objectMapper.convertValue(response, new TypeReference<Map<String, Object>>() {
        });
    }

    private JsonNode sendRequest(String path, String method, String body) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(RAZORPAY_API_BASE + path))
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", basicAuthHeader())
                .header("Content-Type", "application/json");

        if ("POST".equalsIgnoreCase(method)) {
            builder.POST(HttpRequest.BodyPublishers.ofString(body == null ? "" : body));
        } else {
            builder.GET();
        }

        try {
            HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            JsonNode json = response.body() == null || response.body().isBlank()
                    ? objectMapper.createObjectNode()
                    : objectMapper.readTree(response.body());

            if (response.statusCode() >= 400) {
                String message = json.path("error").path("description").asText();
                if (message == null || message.isBlank()) {
                    message = "Razorpay request failed";
                }
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
            }

            return json;
        } catch (IOException e) {
            log.error("Razorpay I/O error", e);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unable to communicate with Razorpay");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Razorpay request interrupted");
        }
    }

    private String basicAuthHeader() {
        String credentials = razorpayKeyId + ":" + razorpayKeySecret;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    private void validateCredentials() {
        if (razorpayKeyId == null || razorpayKeyId.isBlank() || razorpayKeySecret == null || razorpayKeySecret.isBlank()) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Razorpay credentials are not configured");
        }
    }

    private long extractAmount(Object amountValue) {
        if (amountValue == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount is required");
        }
        try {
            long amount = Long.parseLong(amountValue.toString());
            if (amount <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be greater than 0");
            }
            return amount;
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be a valid integer");
        }
    }

    private int extractInteger(Object value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Value must be a valid integer");
        }
    }

    private Integer extractNullableInteger(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Value must be a valid integer");
        }
    }

    private String required(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return value;
    }

    private String stringValue(Object value) {
        return value == null ? null : value.toString();
    }

    private String mapToRazorpayPeriod(String period) {
        if (period == null || period.isBlank()) {
            return null;
        }
        return switch (period.toUpperCase()) {
            case "DAY", "DAILY" -> "daily";
            case "WEEK", "WEEKLY" -> "weekly";
            case "MONTH", "MONTHLY" -> "monthly";
            case "QUARTER", "QUARTERLY" -> "quarterly";
            case "YEAR", "YEARLY" -> "yearly";
            default -> null;
        };
    }

    private String generateSignature(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to verify Razorpay signature");
        }
    }
}
