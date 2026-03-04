package com.app.relayhook.Controller;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.boot.autoconfigure.graphql.GraphQlProperties.Http;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.method.P;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.relayhook.DTO.IntegrationsDTO;
import com.app.relayhook.DTO.WorkflowDTO;
import com.app.relayhook.DTO.WorkflowDataWriteDTO;
import com.app.relayhook.DTO.WorkflowRequestsDTO;
import com.app.relayhook.DTO.WorkflowResponseDTO;
import com.app.relayhook.Models.ScheduleChanges;
import com.app.relayhook.Models.UserIntegrationsCredentials;
import com.app.relayhook.Models.Workflow;
import com.app.relayhook.Models.WorkflowExecution;
import com.app.relayhook.Service.MainService;
import com.fasterxml.jackson.databind.JsonNode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Slf4j
@RequestMapping("/api/v1")
@RestController
@CrossOrigin(origins = { "http://localhost:4200" }, allowCredentials = "true")
@RequiredArgsConstructor
public class MainController {

    private final MainService mainService;

    @PostMapping("/save-workflow")
    public Object saveWorkflow(HttpServletRequest request, @RequestBody WorkflowDTO workflowDTO) {
        Long userId = (Long) request.getAttribute("userId");
        return mainService.saveWorkflow(userId, workflowDTO);
    }

    @PostMapping("/update-workflow/{id}")
    public Workflow updateWorkflow(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        return mainService.updateWorkflow(id, updates);
    }

    @GetMapping("/get-user-workflows")
    public Page<WorkflowResponseDTO> getUserWorkflows(HttpServletRequest request,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10) Pageable pageable) {
        return mainService.getUserWorkflows(request, search, pageable);
    }

    @GetMapping("/get-workflow-secret/{id}")
    public Map<String, Object> getWorkflowSecret(HttpServletRequest request,
            @PathVariable Long id) {
        return Map.of("secret", mainService.getWorkflowSecret(id));
    }

    @GetMapping("/review-workflow/{id}")
    public Map<String, Object> reviewWorkflow(HttpServletRequest request,
            @PathVariable Long id) {
        return mainService.reviewWorkflow(id);
    }

    @GetMapping("/review-workflow-action/{id}")
    public Map<String, Object> reviewWorkflowAction(
            @PathVariable Long id,
            @RequestParam String decision) {
        return mainService.reviewWorkflowAction(id, decision);
    }

    @GetMapping("/get-official-workflows")
    public Page<WorkflowResponseDTO> getOfficialWorkflows(HttpServletRequest request,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10) Pageable pageable) {
        return mainService.getOfficialWorkflows(search, pageable);
    }

    @GetMapping("/get-workflow-analysis/{id}")
    public Map<String, Object> getWorkflowAnalysis(HttpServletRequest request,
            @PathVariable long id) {
        Long userId = (long) request.getAttribute("userId");
        return mainService.getWorkflowLifetimeAnalysis(id, userId);
    }

    @PostMapping("/validate-integrations")
    public Object validateActiveIntegrations(HttpServletRequest request, @RequestBody Map<String,Set<String>> integrations) {
        Long userId = (long) request.getAttribute("userId");
        return mainService.validateActiveIntegrations(userId, integrations.getOrDefault("integrations", new HashSet<>()));
    }

    @GetMapping("/get-active-integrations")
    public Object getAllIntegrations(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10) Pageable pageable) {
        return mainService.getAllIntegrations(pageable, search);
    }

    @GetMapping("/get-integrations")
    public Page<IntegrationsDTO> getIntegrations(
        HttpServletRequest request,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10) Pageable pageable) {
        Long userId = (long) request.getAttribute("userId");
        return mainService.getIntegrations(pageable, search, userId);
    }

    @GetMapping("/get-credentials-for-integration")
    public Object getCredentialForIntegration(
        HttpServletRequest request,
            @RequestParam(required = false) String slug) {
        Long userId = (long) request.getAttribute("userId");
        return mainService.getCredentialsForIntegration(slug,userId);
    }

    @PostMapping("/save-workflow-request")
    public Object saveWorkflowRequests(HttpServletRequest request,
            @RequestBody WorkflowRequestsDTO workflowRequestsDTO) {
        Long userId = (Long) request.getAttribute("userId");
        return mainService.saveWorkflowRequest(workflowRequestsDTO, userId);
    }

    @PostMapping("edit-workflow-details/{id}")
    public Object editWorkflowDetails(HttpServletRequest request,
            @PathVariable Long id,
            WorkflowDataWriteDTO map) {
        Long userId = (Long) request.getAttribute("userId");
        return mainService.editWorkflowDetails(map, id, userId);
    }

    @PostMapping("/test-integration-node")
    public Object TestIntegrationNode(HttpServletRequest request,
            @RequestBody JsonNode object) {
        Long userId = (Long) request.getAttribute("userId");
        return mainService.TestIntegrationNode(object, userId);
    }

    @GetMapping("/get-workflow-requests")
    public Page<WorkflowRequestsDTO> getWorkflowRequest(HttpServletRequest request,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10) Pageable pageable) {
        return mainService.getWorkflowRequest(request, search, pageable);
    }

    @GetMapping("/get-scheduled-changes")
    public Page<ScheduleChanges> getScheduledChanges(HttpServletRequest request,
            @RequestParam(required = false) String search,
            @RequestParam(required = true) Long id,
            @PageableDefault(size = 10) Pageable pageable) {
        return mainService.getScheduledChanges(pageable, search, (Long) request.getAttribute("userId"), id);
    }

    @PostMapping("/save-scheduled-changes-request")
    public ScheduleChanges saveScheduledChangesRequest(HttpServletRequest request,
            @RequestBody Map<String, Object> map) {
        Long userId = (Long) request.getAttribute("userId");
        return mainService.saveScheduleChanges(map, userId);
    }

    @PostMapping("/save-user-integration")
    public UserIntegrationsCredentials saveUserIntegration(HttpServletRequest request,
            @RequestBody Map<String, Object> map) {
        Long userId = (Long) request.getAttribute("userId");
        return mainService.saveUserIntegration(map, userId);
    }

    @PostMapping("/update-user-details")
    public Map<String, String> updateUserDetails(HttpServletRequest request, @RequestBody Map<String, String> map) {
        Long userId = (Long) request.getAttribute("userId");
        return mainService.updateUserDetails(map, userId);
    }

    @PostMapping("/send-new-password")
    public Map<String, String> sendNewPassword(HttpServletRequest request, @RequestBody Map<String,String> map){
        return mainService.sendNewPassword(map);
    }

    @GetMapping("/confirm-password-reset")
    public Map<String, String> confirmPasswordReset(@RequestParam String token , @RequestParam String email){
        return mainService.confirmPasswordReset(token, email);
    }

    @GetMapping("/me")
    public Map<String, Object> me(HttpServletRequest request, HttpServletResponse response) {
        Long userId = (Long) request.getAttribute("userId");
        return mainService.me(userId);
    }

    @GetMapping("/workflow-details/{id}")
    public Map<String, Object> getWorkflowStatistics(
            HttpServletRequest request,
            @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        return mainService.getWorkflowStatistics(userId, id);
    }

    @GetMapping("/executed-workflow-details/{id}")
    public Page<WorkflowExecution> getWorkflowExecution(
            HttpServletRequest request,
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long userId = (Long) request.getAttribute("userId");
        return mainService.getWorkflowExecution(userId, id, page, size);
    }

    @GetMapping("/executed-workflow-nodes/{id}")
    public Object getExecutedWorkflowNodes(HttpServletRequest request, @PathVariable long id){
        long userId = (long) request.getAttribute("userId");
        return mainService.getExecutedWorkflowNodes(userId, id);
    }

    @GetMapping("/get-workflow/{id}")
    public Object getWorkflow(HttpServletRequest request, @PathVariable long id){
        long userId = (long) request.getAttribute("userId");
        return mainService.getWorkflow(userId, id);
    }

    @GetMapping("/send-new-integration-announcement")
    public void sendNewIntegrationAnnouncement(HttpServletRequest request) {
        mainService.sendNewIntegrationAnnouncement();
    }
}
