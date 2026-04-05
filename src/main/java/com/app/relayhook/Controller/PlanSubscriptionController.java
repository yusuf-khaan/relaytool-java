package com.app.relayhook.Controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.app.relayhook.Models.MasterPlan;
import com.app.relayhook.Models.UserPlanSubscription;
import com.app.relayhook.Service.PlanSubscriptionService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/plans")
@CrossOrigin(origins = { "http://localhost:4200" }, allowCredentials = "true")
@RequiredArgsConstructor
public class PlanSubscriptionController {

    private final PlanSubscriptionService planSubscriptionService;

    @PostMapping("/master")
    public MasterPlan createMasterPlan(HttpServletRequest request, @RequestBody Map<String, Object> payload) {
        Long userId = (Long) request.getAttribute("userId");
        return planSubscriptionService.createMasterPlan(userId, payload);
    }

    @GetMapping("/master")
    public List<MasterPlan> getMasterPlans(@RequestParam(defaultValue = "true") Boolean activeOnly) {
        return planSubscriptionService.getMasterPlans(activeOnly);
    }

    @GetMapping("/master/{id}")
    public MasterPlan getMasterPlan(@PathVariable Long id) {
        return planSubscriptionService.getMasterPlan(id);
    }

    @PutMapping("/master/{id}")
    public MasterPlan updateMasterPlan(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return planSubscriptionService.updateMasterPlan(id, payload);
    }

    @DeleteMapping("/master/{id}")
    public Map<String, String> deleteMasterPlan(@PathVariable Long id) {
        return planSubscriptionService.deleteMasterPlan(id);
    }

    @PostMapping("/subscribe/{masterPlanId}")
    public Map<String, Object> startSubscription(
            HttpServletRequest request,
            @PathVariable Long masterPlanId,
            @RequestBody(required = false) Map<String, Object> payload) {
        Long userId = (Long) request.getAttribute("userId");
        return planSubscriptionService.startSubscription(userId, masterPlanId, payload == null ? Map.of() : payload);
    }

    @GetMapping("/my-subscriptions")
    public List<UserPlanSubscription> getMySubscriptions(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return planSubscriptionService.getUserSubscriptions(userId);
    }

    @GetMapping("/my-subscriptions/{id}")
    public UserPlanSubscription getMySubscription(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        return planSubscriptionService.getUserSubscription(userId, id);
    }

    @PostMapping("/my-subscriptions/{id}/cancel")
    public UserPlanSubscription cancelSubscription(
            HttpServletRequest request,
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> payload) {
        Long userId = (Long) request.getAttribute("userId");
        return planSubscriptionService.cancelSubscription(userId, id, payload == null ? Map.of() : payload);
    }
}
