package com.app.relayhook.Controller;

import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.relayhook.Service.PlanSubscriptionService;
import com.app.relayhook.Service.RazorpayService;
import com.fasterxml.jackson.databind.JsonNode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/razorpay")
@CrossOrigin(origins = { "http://localhost:4200" }, allowCredentials = "true")
@RequiredArgsConstructor
public class RazorpayController {

    private final RazorpayService razorpayService;
    private final PlanSubscriptionService planSubscriptionService;

    @GetMapping("/key")
    public Map<String, Object> getRazorpayKey() {
        return razorpayService.getPublicConfig();
    }

    @PostMapping("/order")
    public Map<String, Object> createOrder(@RequestBody Map<String, Object> payload) {
        return razorpayService.createOrder(payload);
    }

    @PostMapping("/verify")
    public Map<String, Object> verifyPayment(@RequestBody Map<String, String> payload) {
        return razorpayService.verifyPayment(payload);
    }

    @PostMapping("/webhook")
    public Map<String, Object> handleWebhook(
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature,
            @RequestBody String payload) {
        log.info("Razorpay webhook received. signaturePresent={}, payloadLength={}",
                signature != null && !signature.isBlank(),
                payload == null ? 0 : payload.length());
        try {
            JsonNode event = razorpayService.validateAndParseWebhook(signature, payload);
            log.info("Razorpay webhook validated. event={}", event.path("event").asText("unknown"));
            planSubscriptionService.processRazorpayWebhookEvent(event);
            Map<String, Object> response = razorpayService.buildWebhookResponse(event);
            log.info("Razorpay webhook processed successfully. event={}", event.path("event").asText("unknown"));
            return response;
        } catch (Exception ex) {
            log.error("Razorpay webhook processing failed. payloadPreview={}",
                    payload == null ? "" : payload.substring(0, Math.min(payload.length(), 500)), ex);
            throw ex;
        }
    }

    @GetMapping("/payment/{paymentId}")
    public Map<String, Object> getPayment(@PathVariable String paymentId) {
        return razorpayService.fetchPayment(paymentId);
    }
}
