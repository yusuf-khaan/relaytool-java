package com.app.relayhook.Controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

import com.app.relayhook.Logs.NodeErrorLogger;
import com.app.relayhook.Models.Users;
import com.app.relayhook.Models.Workflow;
import com.app.relayhook.Repository.UsersRepository;
import com.app.relayhook.Repository.WorkflowRepository;
import com.app.relayhook.SecurityConfig.Cookies;
import com.app.relayhook.Service.WebhookService;
import com.app.relayhook.Service.WorkflowExecutorService;
import com.app.relayhook.Utils.Utils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1")
public class WebhookController {

    private final WebhookService webhookService;
    private final WorkflowExecutorService workflowExecutorService;
    private final WorkflowRepository workflowRepository;
    private final ObjectMapper objectMapper;
    private final UsersRepository usersRepository;
    private final Cookies cookies;

    @PostMapping({ "hook/{workflowSecretId}" })
    public Object createExecutionOfWorkflow(
            HttpServletRequest request,
            @RequestHeader(value = "RelayToken", required = false) String relaytoken,
            @PathVariable(required = false) String workflowSecretId) throws IOException {
        Workflow workflow;

        String jwt = cookies.getJwtFromCookie(request);
        if (jwt != null && !jwt.isBlank()) {
            Long userId;
            try {
                userId = cookies.getUserIdFromCookie(request);
            } catch (RuntimeException ex) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid User");
            }

            if (workflowSecretId == null || workflowSecretId.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "workflowSecretId is required for UI requests");
            }

            workflow = workflowRepository.findById(Long.parseLong(workflowSecretId))
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Workflow not found"));
        } else {
            if (workflowSecretId == null || workflowSecretId.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "workflowSecretId is required");
            }

            workflow = workflowRepository.findByWorkflowSecretId(workflowSecretId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Workflow not found"));
        }

        String contentType = request.getContentType();
        JsonNode payload = null;
        if (contentType != null && contentType.contains("multipart/form-data")) {
            MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
            MultipartFile file = multipartRequest.getFile("file");
            if (file != null && !file.isEmpty()) {
                List<Map<String, Object>> fileData = Utils.fileToJson(file);
                payload = objectMapper.valueToTree(fileData);
            }
        } else {
            String body = request.getReader()
                    .lines()
                    .collect(Collectors.joining(System.lineSeparator()));
            if (body != null && !body.isEmpty()) {
                payload = objectMapper.readTree(body);
            }
        }
        log.info("Payload: {}", payload);
        Boolean runWorkflow = workflow.getRunWorkflowWithoutRelaytoken();
        if (!Boolean.TRUE.equals(runWorkflow)) {
            if (relaytoken == null || relaytoken.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "RelayToken is required to trigger this workflow");
            }
        } else {
            if (relaytoken == null || relaytoken.isEmpty()) {
                relaytoken = workflow.getUser().getRelaytoken();
            }
        }
        return workflowExecutorService
                .executeAndPersistWorkflow(workflow, payload, relaytoken);
    }

    @GetMapping("/hook/facebook")
    public ResponseEntity<?> facebookWebhook(HttpServletRequest request) {
        String mode = request.getParameter("hub.mode");
        String challenge = request.getParameter("hub.challenge");
        String verifyToken = request.getParameter("hub.verify_token");
        System.out.println("Mode: " + mode);
        System.out.println("Challenge: " + challenge);
        System.out.println("Verify Token: " + verifyToken);
        if (challenge != null) {
            return ResponseEntity.ok(challenge);
        }
        try {
            String body = request.getReader()
                    .lines()
                    .collect(Collectors.joining(System.lineSeparator()));
            if (body != null && !body.isEmpty()) {
                JsonNode payload = objectMapper.readTree(body);
                System.out.println("Webhook Payload: " + payload);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ResponseEntity.ok(challenge);
    }

    @PostMapping("/hook/facebook")
    public ResponseEntity<?> facebookWebhookEvents(HttpServletRequest request) {
        JsonNode payload = null;
        try {
            String body = request.getReader()
                    .lines()
                    .collect(Collectors.joining(System.lineSeparator()));
            if (body != null && !body.isEmpty()) {
                payload = objectMapper.readTree(body);
                System.out.println("Webhook Payload: " + payload);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        Workflow workflow = workflowRepository.findById(1L)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Workflow not found"));
        Users user = usersRepository.findByEmail("user@example.com").orElse(null);
        String relayToken = user.getRelaytoken();
        return ResponseEntity.ok(workflowExecutorService
                .executeAndPersistWorkflow(workflow, payload, relayToken));
    }
}
