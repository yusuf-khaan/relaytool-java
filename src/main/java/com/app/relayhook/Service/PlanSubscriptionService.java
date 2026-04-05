package com.app.relayhook.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.app.relayhook.Models.MasterPlan;
import com.app.relayhook.Models.UserPlanSubscription;
import com.app.relayhook.Models.Users;
import com.app.relayhook.Repository.MasterPlanRepository;
import com.app.relayhook.Repository.UserPlanSubscriptionRepository;
import com.app.relayhook.Repository.UsersRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlanSubscriptionService {

    private final MasterPlanRepository masterPlanRepository;
    private final UserPlanSubscriptionRepository userPlanSubscriptionRepository;
    private final UsersRepository usersRepository;
    private final RazorpayService razorpayService;
    private final ObjectMapper objectMapper;

    public MasterPlan createMasterPlan(Long userId, Map<String, Object> payload) {
        ensureSuperAdmin(userId);
        MasterPlan plan = new MasterPlan();
        plan.setCode(requiredString(payload.get("code"), "code is required").toUpperCase());
        applyPlanPayload(plan, payload, true);

        masterPlanRepository.findByCodeIgnoreCase(plan.getCode()).ifPresent(existing -> {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Plan code already exists");
        });

        return masterPlanRepository.save(plan);
    }

    public List<MasterPlan> getMasterPlans(Boolean activeOnly) {
        if (Boolean.TRUE.equals(activeOnly)) {
            return masterPlanRepository.findByActiveTrueOrderBySortOrderAscIdAsc();
        }
        return masterPlanRepository.findAll();
    }

    public MasterPlan getMasterPlan(Long id) {
        return masterPlanRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Master plan not found"));
    }

    public MasterPlan updateMasterPlan(Long id, Map<String, Object> payload) {
        MasterPlan plan = getMasterPlan(id);
        String previousPlanFingerprint = buildRazorpayPlanFingerprint(plan);

        if (payload.containsKey("code")) {
            String nextCode = requiredString(payload.get("code"), "code is required").toUpperCase();
            masterPlanRepository.findByCodeIgnoreCase(nextCode)
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Plan code already exists");
                    });
            plan.setCode(nextCode);
        }
        applyPlanPayload(plan, payload, false);

        if (!previousPlanFingerprint.equals(buildRazorpayPlanFingerprint(plan))) {
            log.info("Resetting cached Razorpay plan id for masterPlanId={} because recurring billing fields changed", id);
            plan.setRazorpayPlanId(null);
        }

        return masterPlanRepository.save(plan);
    }

    public Map<String, String> deleteMasterPlan(Long id) {
        MasterPlan plan = getMasterPlan(id);
        masterPlanRepository.delete(plan);
        return Map.of("message", "Master plan deleted successfully");
    }

    public Map<String, Object> startSubscription(Long userId, Long masterPlanId, Map<String, Object> payload) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not found"));
        MasterPlan plan = getMasterPlan(masterPlanId);
        if (!Boolean.TRUE.equals(plan.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected plan is not active");
        }

        UserPlanSubscription subscription = new UserPlanSubscription();
        subscription.setUser(user);
        subscription.setMasterPlan(plan);
        subscription.setStatus("INITIATED");
        subscription.setPaymentStatus("CREATED");
        subscription.setType(plan.getType());
        subscription.setBillingCycleUnit(plan.getBillingCycleUnit());
        subscription.setBillingCycleCount(plan.getBillingCycleCount());
        subscription.setAmount(plan.getAmount());
        subscription.setCurrency(plan.getCurrency());
        subscription.setTrialStartDate(plan.getTrialDays() != null && plan.getTrialDays() > 0 ? LocalDateTime.now() : null);
        subscription.setTrialEndDate(plan.getTrialDays() != null && plan.getTrialDays() > 0
                ? LocalDateTime.now().plusDays(plan.getTrialDays()) : null);
        subscription.setMetadata(objectMapper.convertValue(payload.get("metadata"), new TypeReference<Map<String, Object>>() {
        }));
        subscription.setRemarks(optionalString(payload.get("remarks")));

        boolean recurringPlan = isRecurringPlan(plan);
        Map<String, Object> checkoutPayload = recurringPlan
                ? createRecurringSubscription(plan, subscription, payload, userId)
                : createOneTimeOrder(plan, subscription, userId);

        UserPlanSubscription saved = userPlanSubscriptionRepository.save(subscription);
        return Map.of(
                "subscription", saved,
                "checkoutType", recurringPlan ? "subscription" : "order",
                "checkout", checkoutPayload,
                "key", razorpayService.getPublicConfig());
    }

    public List<UserPlanSubscription> getUserSubscriptions(Long userId) {
        return userPlanSubscriptionRepository.findByUser_IdOrderByCreatedAtDesc(userId);
    }

    public UserPlanSubscription getUserSubscription(Long userId, Long subscriptionId) {
        return userPlanSubscriptionRepository.findByIdAndUser_Id(subscriptionId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Subscription not found"));
    }

    public UserPlanSubscription cancelSubscription(Long userId, Long subscriptionId, Map<String, String> payload) {
        UserPlanSubscription subscription = getUserSubscription(userId, subscriptionId);
        subscription.setStatus("CANCELLED");
        subscription.setPaymentStatus("CANCELLED");
        subscription.setCancelledAt(LocalDateTime.now());
        subscription.setRemarks(defaultIfBlank(optionalString(payload.get("remarks")), subscription.getRemarks()));
        return userPlanSubscriptionRepository.save(subscription);
    }

    public void processRazorpayWebhookEvent(JsonNode event) {
        String eventName = event.path("event").asText("");
        JsonNode payload = event.path("payload");
        log.info("Processing Razorpay webhook event={}", eventName);

        JsonNode paymentEntity = payload.path("payment").path("entity");
        if (!paymentEntity.isMissingNode() && !paymentEntity.isNull()) {
            log.info("Razorpay webhook contains payment entity. event={}, paymentId={}, orderId={}",
                    eventName,
                    paymentEntity.path("id").asText(null),
                    paymentEntity.path("order_id").asText(null));
            applyPaymentEvent(eventName, paymentEntity);
        }

        JsonNode subscriptionEntity = payload.path("subscription").path("entity");
        if (!subscriptionEntity.isMissingNode() && !subscriptionEntity.isNull()) {
            log.info("Razorpay webhook contains subscription entity. event={}, subscriptionId={}",
                    eventName,
                    subscriptionEntity.path("id").asText(null));
            applySubscriptionEvent(eventName, subscriptionEntity);
        }
    }

    private void applyPaymentEvent(String eventName, JsonNode paymentEntity) {
        String orderId = paymentEntity.path("order_id").asText(null);
        String paymentId = paymentEntity.path("id").asText(null);

        Optional<UserPlanSubscription> subscriptionOpt = Optional.empty();
        if (orderId != null && !orderId.isBlank()) {
            subscriptionOpt = userPlanSubscriptionRepository.findByRazorpayOrderId(orderId);
        }
        if (subscriptionOpt.isEmpty() && paymentId != null && !paymentId.isBlank()) {
            subscriptionOpt = userPlanSubscriptionRepository.findByRazorpayPaymentId(paymentId);
        }
        if (subscriptionOpt.isEmpty()) {
            String paymentSubscriptionId = paymentEntity.path("subscription_id").asText(null);
            if (paymentSubscriptionId != null && !paymentSubscriptionId.isBlank()) {
                subscriptionOpt = userPlanSubscriptionRepository.findByRazorpaySubscriptionId(paymentSubscriptionId);
            }
        }
        if (subscriptionOpt.isEmpty()) {
            log.warn("No local subscription found for Razorpay payment webhook. event={}, orderId={}, paymentId={}",
                    eventName, orderId, paymentId);
            return;
        }

        UserPlanSubscription subscription = subscriptionOpt.get();
        log.info("Matched payment webhook to local subscriptionId={}", subscription.getId());
        subscription.setRazorpayPaymentId(paymentId);
        subscription.setRazorpayOrderId(defaultIfBlank(orderId, subscription.getRazorpayOrderId()));
        subscription.setRazorpaySubscriptionId(defaultIfBlank(paymentEntity.path("subscription_id").asText(null),
                subscription.getRazorpaySubscriptionId()));
        subscription.setRazorpayInvoiceId(defaultIfBlank(paymentEntity.path("invoice_id").asText(null),
                subscription.getRazorpayInvoiceId()));

        switch (eventName) {
            case "payment.authorized" -> {
                subscription.setPaymentStatus(defaultIfBlank(paymentEntity.path("status").asText(null), "authorized"));
                subscription.setStatus("PAYMENT_PENDING");
            }
            case "payment.captured", "order.paid" -> activateSubscription(subscription, paymentEntity.path("status").asText(null));
            case "payment.failed" -> {
                subscription.setPaymentStatus(defaultIfBlank(paymentEntity.path("status").asText(null), "failed"));
                subscription.setStatus("FAILED");
            }
            case "payment.refunded" -> {
                subscription.setPaymentStatus(defaultIfBlank(paymentEntity.path("status").asText(null), "refunded"));
                subscription.setStatus("CANCELLED");
            }
            default -> {
                log.info("Ignoring unsupported payment webhook event={} for subscriptionId={}",
                        eventName, subscription.getId());
                return;
            }
        }

        Map<String, Object> metadata = subscription.getMetadata() == null ? new HashMap<>() : new HashMap<>(subscription.getMetadata());
        metadata.put("lastWebhookEvent", eventName);
        metadata.put("lastWebhookPayload", objectMapper.convertValue(paymentEntity, new TypeReference<Map<String, Object>>() {
        }));
        subscription.setMetadata(metadata);
        log.info("Saving subscription after payment webhook. subscriptionId={}, status={}, paymentStatus={}",
                subscription.getId(), subscription.getStatus(), subscription.getPaymentStatus());
        userPlanSubscriptionRepository.save(subscription);
    }

    private void applySubscriptionEvent(String eventName, JsonNode subscriptionEntity) {
        String razorpaySubscriptionId = subscriptionEntity.path("id").asText(null);
        if (razorpaySubscriptionId == null || razorpaySubscriptionId.isBlank()) {
            log.warn("Subscription webhook received without subscription id. event={}", eventName);
            return;
        }

        List<UserPlanSubscription> subscriptions = userPlanSubscriptionRepository.findByRazorpaySubscriptionId(razorpaySubscriptionId)
                .stream()
                .toList();
        if (subscriptions.isEmpty()) {
            log.warn("No local subscription found for Razorpay subscription webhook. event={}, subscriptionId={}",
                    eventName, razorpaySubscriptionId);
        }
        for (UserPlanSubscription subscription : subscriptions) {
            log.info("Matched subscription webhook to local subscriptionId={}", subscription.getId());
            subscription.setRazorpaySubscriptionId(razorpaySubscriptionId);
            if ("subscription.cancelled".equals(eventName) || "subscription.completed".equals(eventName)) {
                subscription.setStatus("subscription.cancelled".equals(eventName) ? "CANCELLED" : "EXPIRED");
                subscription.setCancelledAt(LocalDateTime.now());
                subscription.setPaymentStatus(defaultIfBlank(subscriptionEntity.path("status").asText(null),
                        subscription.getPaymentStatus()));
            } else if ("subscription.activated".equals(eventName) || "subscription.charged".equals(eventName)) {
                activateSubscription(subscription, subscriptionEntity.path("status").asText(null));
            }
            Map<String, Object> metadata = subscription.getMetadata() == null ? new HashMap<>() : new HashMap<>(subscription.getMetadata());
            metadata.put("lastWebhookEvent", eventName);
            metadata.put("subscriptionRawStatus", subscriptionEntity.path("status").asText(null));
            metadata.put("lastWebhookPayload", objectMapper.convertValue(subscriptionEntity, new TypeReference<Map<String, Object>>() {
            }));
            subscription.setMetadata(metadata);
            log.info("Saving subscription after subscription webhook. subscriptionId={}, status={}, paymentStatus={}",
                    subscription.getId(), subscription.getStatus(), subscription.getPaymentStatus());
            userPlanSubscriptionRepository.save(subscription);
        }
    }

    private void activateSubscription(UserPlanSubscription subscription, String paymentStatus) {
        LocalDateTime now = LocalDateTime.now();
        log.info("Activating subscriptionId={}", subscription.getId());
        subscription.setPaymentStatus(defaultIfBlank(paymentStatus, "captured"));
        subscription.setStatus("ACTIVE");
        subscription.setStartDate(subscription.getStartDate() == null ? now : subscription.getStartDate());
        subscription.setLastPaymentAt(now);

        LocalDateTime baseStart = subscription.getStartDate() == null ? now : subscription.getStartDate();
        LocalDateTime endDate = calculateEndDate(baseStart, subscription.getBillingCycleUnit(),
                subscription.getBillingCycleCount());
        subscription.setEndDate(endDate);
        subscription.setNextBillingDate("RECURRING".equalsIgnoreCase(subscription.getType()) ? endDate : null);
    }

    private LocalDateTime calculateEndDate(LocalDateTime startDate, String unit, Integer count) {
        int duration = count == null || count < 1 ? 1 : count;
        String normalizedUnit = normalizeValue(unit, "MONTH");
        return switch (normalizedUnit) {
            case "DAY" -> startDate.plusDays(duration);
            case "WEEK" -> startDate.plusWeeks(duration);
            case "YEAR" -> startDate.plusYears(duration);
            default -> startDate.plusMonths(duration);
        };
    }

    private String requiredString(Object value, String message) {
        String stringValue = optionalString(value);
        if (stringValue == null || stringValue.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return stringValue;
    }

    private String optionalString(Object value) {
        return value == null ? null : value.toString();
    }

    private String defaultIfBlank(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }

    private BigDecimal extractBigDecimal(Object value, String message) {
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        try {
            BigDecimal amount = new BigDecimal(value.toString());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be greater than 0");
            }
            return amount;
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be a valid number");
        }
    }

    private Integer extractInteger(Object value, Integer defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid numeric value");
        }
    }

    private String normalizeValue(Object value, String defaultValue) {
        String stringValue = optionalString(value);
        if (stringValue == null || stringValue.isBlank()) {
            return defaultValue;
        }
        return stringValue.trim().toUpperCase();
    }

    private void applyPlanPayload(MasterPlan plan, Map<String, Object> payload, boolean isCreate) {
        if (isCreate || payload.containsKey("name")) {
            plan.setName(requiredString(payload.get("name"), "name is required"));
        }
        if (isCreate || payload.containsKey("description")) {
            plan.setDescription(optionalString(payload.get("description")));
        }
        if (isCreate || payload.containsKey("amount")) {
            plan.setAmount(extractBigDecimal(payload.get("amount"), "amount is required"));
        }
        if (isCreate || payload.containsKey("currency")) {
            plan.setCurrency(defaultIfBlank(optionalString(payload.get("currency")), "INR"));
        }
        if (isCreate || payload.containsKey("type")) {
            plan.setType(normalizeValue(payload.get("type"), defaultIfBlank(plan.getType(), "RECURRING")));
        }
        if (isCreate || payload.containsKey("billingCycleUnit")) {
            plan.setBillingCycleUnit(
                    normalizeValue(payload.get("billingCycleUnit"), defaultIfBlank(plan.getBillingCycleUnit(), "MONTH")));
        }
        if (isCreate || payload.containsKey("billingCycleCount")) {
            plan.setBillingCycleCount(extractInteger(payload.get("billingCycleCount"), defaultInteger(plan.getBillingCycleCount(), 1)));
        }
        if (isCreate || payload.containsKey("totalBillingCycles")) {
            plan.setTotalBillingCycles(extractInteger(payload.get("totalBillingCycles"),
                    defaultInteger(plan.getTotalBillingCycles(), 12)));
        }
        if (isCreate || payload.containsKey("trialDays")) {
            plan.setTrialDays(extractInteger(payload.get("trialDays"), defaultInteger(plan.getTrialDays(), 0)));
        }
        if (isCreate || payload.containsKey("active")) {
            plan.setActive(payload.get("active") == null ? true : Boolean.parseBoolean(payload.get("active").toString()));
        }
        if (isCreate || payload.containsKey("sortOrder")) {
            plan.setSortOrder(extractInteger(payload.get("sortOrder"), defaultInteger(plan.getSortOrder(), 0)));
        }
        if (payload.containsKey("features") || isCreate) {
            plan.setFeatures(objectMapper.convertValue(payload.get("features"), new TypeReference<List<String>>() {
            }));
        }
        if (payload.containsKey("metadata") || isCreate) {
            plan.setMetadata(objectMapper.convertValue(payload.get("metadata"), new TypeReference<Map<String, Object>>() {
            }));
        }
    }

    private Map<String, Object> createOneTimeOrder(MasterPlan plan, UserPlanSubscription subscription, Long userId) {
        subscription.setStatus("PAYMENT_PENDING");
        Map<String, Object> orderPayload = new HashMap<>();
        orderPayload.put("amount", plan.getAmount().multiply(BigDecimal.valueOf(100)).longValue());
        orderPayload.put("currency", plan.getCurrency());
        orderPayload.put("receipt", "plan_" + plan.getCode() + "_" + System.currentTimeMillis());
        orderPayload.put("notes", Map.of(
                "userId", String.valueOf(userId),
                "masterPlanId", String.valueOf(plan.getId()),
                "planCode", plan.getCode(),
                "subscriptionType", plan.getType()));

        Map<String, Object> order = razorpayService.createOrder(orderPayload);
        subscription.setRazorpayOrderId(optionalString(order.get("id")));
        return order;
    }

    private Map<String, Object> createRecurringSubscription(MasterPlan plan, UserPlanSubscription subscription,
            Map<String, Object> payload, Long userId) {
        String razorpayPlanId = ensureRazorpayPlan(plan);
        int totalCount = extractInteger(payload.get("totalCount"), defaultInteger(plan.getTotalBillingCycles(), 12));

        Map<String, Object> subscriptionPayload = new HashMap<>();
        subscriptionPayload.put("plan_id", razorpayPlanId);
        subscriptionPayload.put("total_count", totalCount);
        subscriptionPayload.put("quantity", 1);
        subscriptionPayload.put("customer_notify", true);
        subscriptionPayload.put("notes", Map.of(
                "userId", String.valueOf(userId),
                "masterPlanId", String.valueOf(plan.getId()),
                "planCode", plan.getCode(),
                "subscriptionType", plan.getType()));

        Map<String, Object> razorpaySubscription = razorpayService.createSubscription(subscriptionPayload);
        subscription.setStatus(defaultIfBlank(optionalString(razorpaySubscription.get("status")), "created").toUpperCase());
        subscription.setPaymentStatus(defaultIfBlank(optionalString(razorpaySubscription.get("status")), "created"));
        subscription.setRazorpaySubscriptionId(optionalString(razorpaySubscription.get("id")));
        if (razorpaySubscription.get("charge_at") instanceof Number chargeAt) {
            subscription.setNextBillingDate(LocalDateTime.ofEpochSecond(chargeAt.longValue(), 0, java.time.ZoneOffset.UTC));
        }
        return razorpaySubscription;
    }

    private String ensureRazorpayPlan(MasterPlan plan) {
        if (plan.getRazorpayPlanId() != null && !plan.getRazorpayPlanId().isBlank()) {
            return plan.getRazorpayPlanId();
        }

        Map<String, Object> planPayload = new HashMap<>();
        planPayload.put("name", plan.getName());
        planPayload.put("description", plan.getDescription());
        planPayload.put("amount", plan.getAmount().multiply(BigDecimal.valueOf(100)).longValue());
        planPayload.put("currency", plan.getCurrency());
        planPayload.put("period", plan.getBillingCycleUnit());
        planPayload.put("interval", plan.getBillingCycleCount());
        planPayload.put("notes", Map.of(
                "masterPlanId", String.valueOf(plan.getId()),
                "planCode", plan.getCode()));

        Map<String, Object> razorpayPlan = razorpayService.createPlan(planPayload);
        String razorpayPlanId = optionalString(razorpayPlan.get("id"));
        plan.setRazorpayPlanId(razorpayPlanId);
        masterPlanRepository.save(plan);
        return razorpayPlanId;
    }

    private boolean isRecurringPlan(MasterPlan plan) {
        return "RECURRING".equalsIgnoreCase(plan.getType())
                && ("MONTH".equalsIgnoreCase(plan.getBillingCycleUnit())
                        || "YEAR".equalsIgnoreCase(plan.getBillingCycleUnit()));
    }

    private int defaultInteger(Integer value, int defaultValue) {
        return value == null ? defaultValue : value;
    }

    private String buildRazorpayPlanFingerprint(MasterPlan plan) {
        return String.join("|",
                defaultIfBlank(plan.getName(), ""),
                defaultIfBlank(plan.getDescription(), ""),
                plan.getAmount() == null ? "" : plan.getAmount().toPlainString(),
                defaultIfBlank(plan.getCurrency(), ""),
                defaultIfBlank(plan.getBillingCycleUnit(), ""),
                String.valueOf(defaultInteger(plan.getBillingCycleCount(), 1)));
    }

    private void ensureSuperAdmin(Long userId) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not found"));

        boolean isSuperAdmin = user.getRoles() != null
                && user.getRoles().stream().anyMatch(role -> "superadmin".equalsIgnoreCase(role));

        if (!isSuperAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only users with role superadmin can create master plans");
        }
    }
}
