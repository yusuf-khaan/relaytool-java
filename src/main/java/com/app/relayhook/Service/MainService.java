package com.app.relayhook.Service;

import java.security.SecureRandom;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import javax.xml.bind.ValidationException;

import org.springframework.boot.autoconfigure.security.SecurityProperties.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;
import com.app.relayhook.Configs.AppConfig;
import com.app.relayhook.DTO.IntegrationsDTO;
import com.app.relayhook.DTO.WorkflowDTO;
import com.app.relayhook.DTO.WorkflowDataWriteDTO;
import com.app.relayhook.DTO.WorkflowNodesDTO;
import com.app.relayhook.DTO.WorkflowRequestsDTO;
import com.app.relayhook.DTO.WorkflowResponseDTO;
import com.app.relayhook.Enums.NodeStatus;
import com.app.relayhook.Enums.NodeType;
import com.app.relayhook.Integrations.Mail.MailAbs;
import com.app.relayhook.Integrations.Relayhook.RelayhookAbs;
import com.app.relayhook.Logs.NodeErrorLogger;
import com.app.relayhook.Models.BlackListedJWT;
import com.app.relayhook.Models.ScheduleChanges;
import com.app.relayhook.Models.SystemIntegrations;
import com.app.relayhook.Models.UserIntegrationsCredentials;
import com.app.relayhook.Models.Users;
import com.app.relayhook.Models.Workflow;
import com.app.relayhook.Models.WorkflowExecution;
import com.app.relayhook.Models.WorkflowNodeExecution;
import com.app.relayhook.Models.WorkflowNodes;
import com.app.relayhook.Models.WorkflowRequests;
import com.app.relayhook.Models.WorkflowNodes.SchemaData;
import com.app.relayhook.Repository.BlackListedJwtRepository;
import com.app.relayhook.Repository.ScheduledChangesRepository;
import com.app.relayhook.Repository.SystemIntegrationsRepository;
import com.app.relayhook.Repository.UserIntegrationsCredentialsRepository;
import com.app.relayhook.Repository.UsersRepository;
import com.app.relayhook.Repository.WorkflowExecutionRepository;
import com.app.relayhook.Repository.WorkflowNodeExecutionRepository;
import com.app.relayhook.Repository.WorkflowNodeRepository;
import com.app.relayhook.Repository.WorkflowRepository;
import com.app.relayhook.Repository.WorkflowRequestsRepository;
import com.app.relayhook.SecurityConfig.JwtUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;

import org.springframework.security.crypto.password.PasswordEncoder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MainService {

    private final WorkflowRepository workflowRepository;
    private final SystemIntegrationsRepository systemIntegrationsRepository;
    private final RelayhookAbs relayhookAbs;
    private final ObjectMapper objectMapper;
    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final WorkflowRequestsRepository workflowRequestsRepository;
    private final ScheduledChangesRepository scheduledChangesRepository;
    private final UserIntegrationsCredentialsRepository userIntegrationsCredentialsRepository;
    private final WorkflowExecutionRepository workflowExecutionRepository;
    private final WorkflowNodeExecutionRepository workflowNodeExecutionRepository;
    private final MailAbs mailAbs;
    private final RelayhookAbs relayhook;
    private final BlackListedJwtRepository blackListedJWTRepository;

    @Value("${app.password-reset.confirm-url:https://relayhook.in/re-authenticate-user}")
    private String passwordResetConfirmUrl;

    @Value("${app.workflow-review.base-url:http://localhost:8080}")
    private String workflowReviewBaseUrl;

    @Transactional
    public Object saveWorkflow(Long userId, WorkflowDTO dto) {
        validateWorkflow(dto);
        Workflow workflow = new Workflow();
        Users users = usersRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "UNAUTHORIZED"));
        if (dto.getId() != null) {
            workflow = workflowRepository.findByIdAndUser_Id(dto.getId(), userId);
        } else {
            workflow.setUser(users);
        }
        if (workflow.getUser().getId() != userId) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "UNAUTHORIZED");
        }
        workflow.setName(dto.getName());
        workflow.setDescription(dto.getDescription());

        workflow.setWorkflowData(objectMapper.convertValue(dto, new TypeReference<Map<String, Object>>() {
        }));

        workflow.setTrigger(dto.getTrigger());
        workflow.setSettings(dto.getSettings());
        workflow.setCanExecuteParallel(dto.getCanExecuteParallel());
        workflow.setIsActive(dto.getIsActive());
        workflow.setSchedule(dto.getSchedule());
        workflow.setWebhookUrl(dto.getWebhookUrl());
        workflow.setMetadata(dto.getMetaData());

        List<WorkflowNodes> nodesList = new ArrayList<>();
        if (dto.getWorkflowNodesData() != null) {
            for (WorkflowNodesDTO levelDTO : dto.getWorkflowNodesData()) {
                if (levelDTO.getNodes() != null) {
                    for (WorkflowNodesDTO.LevelWrapper nodeDTO : levelDTO.getNodes()) {
                        WorkflowNodes node = new WorkflowNodes();
                        node.setLevel(levelDTO.getLevel());
                        node.setNodeId(nodeDTO.getNodeId());
                        node.setInputNodes(nodeDTO.getInputSources());
                        node.setOutputNodes(nodeDTO.getOutputSources());
                        node.setNodeData(objectMapper.convertValue(nodeDTO.getNodeData(),
                                new TypeReference<Map<String, Object>>() {
                                }));
                        node.setNodeType(levelDTO.getNodeType());
                        node.setWorkflow(workflow);
                        node.setCanExecuteParallel(levelDTO.getCanExecuteParallel());
                        node.setRetriesLeft(nodeDTO.getRetry() != null ? nodeDTO.getRetry() : 3);
                        node.setSchemaData(nodeDTO.getSchemaData());
                        node.setProvider(nodeDTO.getNodeData().getObject().getProvider());
                        nodesList.add(node);
                    }
                }
            }
        }

        if (workflow.getWorkflowNodesData() == null) {
            workflow.setWorkflowNodesData(new ArrayList<>());
        }
        workflow.getWorkflowNodesData().clear();
        workflow.getWorkflowNodesData().addAll(nodesList);
        Workflow savedWorkflow = workflowRepository.save(workflow);
        return savedWorkflow;
    }

    private void validateWorkflow(WorkflowDTO dto) {
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Workflow name is required.");
        }

        if (dto.getWorkflowNodesData() == null || dto.getWorkflowNodesData().isEmpty()) {
            throw new IllegalArgumentException("Workflow must contain at least one node level.");
        }

        List<WorkflowNodesDTO.LevelWrapper> allNodes = new ArrayList<>();
        for (WorkflowNodesDTO levelDTO : dto.getWorkflowNodesData()) {
            if (levelDTO.getNodes() != null) {
                allNodes.addAll(levelDTO.getNodes());
            }
        }

        if (allNodes.isEmpty()) {
            throw new IllegalArgumentException("Workflow must contain at least one node.");
        }

        List<Integer> nodeIds = new ArrayList<>();
        for (WorkflowNodesDTO.LevelWrapper node : allNodes) {
            if (node.getNodeId() == null) {
                throw new IllegalArgumentException("Each node must have a nodeId.");
            }
            if (nodeIds.contains(node.getNodeId())) {
                throw new IllegalArgumentException("Duplicate nodeId found: " + node.getNodeId());
            }
            nodeIds.add(node.getNodeId());
        }

        for (WorkflowNodesDTO.LevelWrapper node : allNodes) {
            if (node.getInputSources() != null && node.getInputSources().contains(node.getNodeId())) {
                throw new IllegalArgumentException("Node " + node.getNodeId() + " cannot reference itself as input.");
            }
            if (node.getOutputSources() != null && node.getOutputSources().contains(node.getNodeId())) {
                throw new IllegalArgumentException("Node " + node.getNodeId() + " cannot reference itself as output.");
            }

            if (node.getInputSources() != null) {
                for (Integer inputId : node.getInputSources()) {
                    if (!nodeIds.contains(inputId)) {
                        throw new IllegalArgumentException(
                                "Node " + node.getNodeId() + " has invalid input reference: " + inputId);
                    }
                }
            }

            if (node.getOutputSources() != null) {
                for (Integer outputId : node.getOutputSources()) {
                    if (!nodeIds.contains(outputId)) {
                        throw new IllegalArgumentException(
                                "Node " + node.getNodeId() + " has invalid output reference: " + outputId);
                    }
                }
            }

            if (node.getNodeData() == null) {
                throw new IllegalArgumentException("Node " + node.getNodeId() + " must have nodeData defined.");
            }
        }
    }

    public Object getAllIntegrations(Pageable pageable, String search) {
        Page<SystemIntegrations> providerPage;
        if (search.isEmpty()) {
            providerPage = systemIntegrationsRepository.findAll(pageable);
        } else {
            providerPage = systemIntegrationsRepository
                    .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(search, search, pageable);
        }
        List<String> providerList = new ArrayList<>();
        for (SystemIntegrations system : providerPage.getContent()) {
            providerList.add(system.getProvider());
        }
        Object providersMetaData = relayhookAbs.getProvidersMetaData(providerList);
        JsonNode json = objectMapper.valueToTree(providersMetaData);
        if (json.isArray()) {
            for (JsonNode node : json) {
                String provider = node.path("provider").asText();
                if (provider == null) {
                    continue;
                }
                JsonNode details = node.path("providerDetails");
                SystemIntegrations providerSystemIntegration = systemIntegrationsRepository.findByProvider(provider);
                String image = providerSystemIntegration.getImage();
                if (!details.isMissingNode() && details.isObject()) {
                    ((ObjectNode) details).put(
                            "image", image);
                }

            }
        }
        return json;
    }

    public Users createUser(Users userDTO, HttpServletResponse response, HttpServletRequest request) {
        userDTO.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        if (userDTO.getRoles() == null || userDTO.getRoles().isEmpty()) {
            userDTO.setRoles(List.of("admin"));
        }
        String jwtToken = jwtUtil.generateToken(userDTO.getUsername());
        ResponseCookie cookie = ResponseCookie.from("jwt", jwtToken)
                .httpOnly(true)
                .secure(true)
                .sameSite("None")
                .path("/")
                .maxAge(7 * 24 * 60 * 60)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return usersRepository.save(userDTO);
    }

    public WorkflowRequests saveWorkflowRequest(WorkflowRequestsDTO workflowRequestsDTO, Long userId) {
        WorkflowRequests workflowRequests = new WorkflowRequests();
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "UNAUTHORIZED"));
        workflowRequests.setEmailToContact(workflowRequestsDTO.email());
        workflowRequests.setDescription(workflowRequestsDTO.description());
        workflowRequests.setName(workflowRequestsDTO.name());
        workflowRequests.setTags(workflowRequestsDTO.tags());
        workflowRequests.setTrigger(workflowRequestsDTO.trigger());
        workflowRequests.setScheduledTimeToContact(workflowRequestsDTO.scheduledTime());
        workflowRequests.setUser(user);
        Map<String, Object> map = Map.of(
                "userName", workflowRequestsDTO.name(),
                "userEmail", workflowRequestsDTO.email(),
                "featureTitle", workflowRequestsDTO.trigger(),
                "featureDescription", workflowRequestsDTO.description());
        String[] foundingMembers = {
                "khanyusuf0966@gmail.com"
        };
        mailAbs.sendTemplateMail(
                foundingMembers,
                "New Feature Request Received",
                "feature-request",
                map);
        return workflowRequestsRepository.save(workflowRequests);
    }

    public void sendNewIntegrationAnnouncement() {
        List<SystemIntegrations> integrations = systemIntegrationsRepository
                .findAll();
        List<Map<String, String>> integrationList = integrations.stream()
                .map(integration -> Map.of(
                        "name", integration.getName(),
                        "image", integration.getImage()
                ))
                .toList();
        List<Users> users = usersRepository.findAll();
        for (Users user : users) {
            Map<String, Object> templateData = Map.of(
                    "name", user.getUsername(),
                    "integrations", integrationList);
            mailAbs.sendTemplateMail(
                    new String[] { user.getEmail() },
                    "New Integrations Now Available on Relayhook",
                    "new-integration-announcement",
                    templateData);
        }
    }

    public Page<WorkflowRequestsDTO> getWorkflowRequest(HttpServletRequest request, String search,
            Pageable pageable) {
        Long userId = (Long) request.getAttribute("userId");
        Page<WorkflowRequests> workflowRequestsPage;
        if (search == null || search.isBlank()) {
            workflowRequestsPage = workflowRequestsRepository.findByUserId(userId, pageable);
        } else {
            workflowRequestsPage = workflowRequestsRepository.findByUserIdAndNameContainingIgnoreCase(userId, search,
                    pageable);
        }
        return workflowRequestsPage.map(req -> new WorkflowRequestsDTO(
                req.getId(),
                req.getName(),
                req.getEmailToContact(),
                req.getDescription(),
                req.getTrigger(),
                req.getTags(),
                req.getStatus(),
                req.getProgress(),
                req.getScheduledTimeToContact()));
    }

    public Map<String, Object> reviewWorkflow(Long id) {
        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Workflow request not found"));
        workflow.setPublishingStatus("under_review");
        Workflow savedWorkflow = workflowRepository.save(workflow);
        String publishUrl = workflowReviewBaseUrl + "/api/v1/review-workflow-action/" + savedWorkflow.getId()
                + "?decision=publish";
        String notPublishUrl = workflowReviewBaseUrl + "/api/v1/review-workflow-action/" + savedWorkflow.getId()
                + "?decision=not_publish";
        Map<String, Object> mailPayload = new HashMap<>();
        mailPayload.put("requestId", savedWorkflow.getId());
        mailPayload.put("name", savedWorkflow.getName());
        mailPayload.put("email", savedWorkflow.getUser() != null ? savedWorkflow.getUser().getEmail() : null);
        mailPayload.put("description", savedWorkflow.getDescription());
        mailPayload.put("status", savedWorkflow.getPublishingStatus());
        mailPayload.put("publishUrl", publishUrl);
        mailPayload.put("notPublishUrl", notPublishUrl);
        mailAbs.sendTemplateMail(
                new String[] { "thekhanyusuf096@gmail.com" },
                "Workflow Request Moved To Under Review",
                "workflow-under-review",
                mailPayload);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Workflow request moved to under_review");
        response.put("id", savedWorkflow.getId());
        response.put("status", savedWorkflow.getPublishingStatus());
        return response;
    }

    public Map<String, Object> reviewWorkflowAction(Long id, String decision) {
        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Workflow not found"));

        String normalizedDecision = decision == null ? "" : decision.trim().toLowerCase();
        String nextStatus;
        if ("publish".equals(normalizedDecision)) {
            nextStatus = "published";
        } else if ("not_publish".equals(normalizedDecision)) {
            nextStatus = "not_published";
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid decision. Use publish or not_publish");
        }

        workflow.setPublishingStatus(nextStatus);
        Workflow savedWorkflow = workflowRepository.save(workflow);
        return Map.of(
                "message", "Workflow review decision applied",
                "id", savedWorkflow.getId(),
                "status", savedWorkflow.getPublishingStatus());
    }

    public Page<WorkflowResponseDTO> getOfficialWorkflows(String search, Pageable pageable) {
        Page<WorkflowResponseDTO> workflowPage;
        Page<Workflow> workflow;
        if (search == null || search.isBlank()) {
            workflow = workflowRepository.findByPublishingStatusOrderByCreatedAtDesc("published", pageable);
        } else {
            workflow = workflowRepository.findByPublishingStatusAndNameContainingIgnoreCase("published", search,
                    pageable);
        }
        workflowPage = workflow.map(wf -> new WorkflowResponseDTO(
                wf.getId(),
                wf.getName(),
                wf.getDescription(),
                Stream.concat(wf.getTrigger().stream(), Stream.of("Webhook")).toList(),
                wf.getCanExecuteParallel(),
                wf.getIsActive(),
                wf.getTags(),
                wf.getWebhookUrl(),
                wf.getPublishingStatus(),
                wf.getUpdatedAt().toLocalDate()));
        return workflowPage;
    }

    public Page<WorkflowResponseDTO> getUserWorkflows(HttpServletRequest request, String search, Pageable pageable) {
        Long userId = (Long) request.getAttribute("userId");
        Page<WorkflowResponseDTO> workflowPage;
        Page<Workflow> workflow;
        if (search == null || search.isBlank()) {
            workflow = workflowRepository.findByUserIdOrderByUpdatedAtDesc(userId, pageable);
        } else {
            workflow = workflowRepository.findByUserIdAndNameContainingIgnoreCaseOrderByUpdatedAtDesc(userId, search,
                    pageable);
        }
        workflowPage = workflow.map(wf -> new WorkflowResponseDTO(
                wf.getId(),
                wf.getName(),
                wf.getDescription(),
                Stream.concat(wf.getTrigger().stream(), Stream.of("Webhook")).toList(),
                wf.getCanExecuteParallel(),
                wf.getIsActive(),
                List.of("Development"),
                wf.getWebhookUrl(),
                wf.getPublishingStatus(),
                wf.getUpdatedAt().toLocalDate()));
        return workflowPage;
    }

    public String getWorkflowSecret(Long workflowId) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Workflow not found"));
        return workflow.getWorkflowSecretId();
    }

    public Page<IntegrationsDTO> getIntegrations(Pageable pageable, String search, Long userId) {
        Page<SystemIntegrations> systemIntegrations;
        if (search == null || search.isBlank()) {
            systemIntegrations = systemIntegrationsRepository.findAll(pageable);
        } else {
            systemIntegrations = systemIntegrationsRepository
                    .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                            search, search, pageable);
        }
        List<String> userSlugs = userIntegrationsCredentialsRepository
                .findSlugsByUserId(userId);
        Set<String> userSlugSet = new HashSet<>(userSlugs);
        return systemIntegrations.map(integration -> new IntegrationsDTO(
                integration.getId(),
                integration.getName(),
                integration.getDescription(),
                integration.getCallbackUrl(),
                integration.getImage(),
                integration.getCategory(),
                integration.getAuthPayload(),
                integration.getCredentialsForAction(),
                integration.getProvider(),
                userSlugSet.contains(integration.getProvider())));
    }

    public Object getCredentialsForIntegration(String slug, Long userId) {
        UserIntegrationsCredentials credentials = userIntegrationsCredentialsRepository
                .findBySlugAndUser_Id(slug, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Credentials not exist"));
        return credentials;
    }

    public Object TestIntegrationNode(JsonNode json, Long userId) {
        JsonNode requestBody = json.path("data");
        String provider = json.path("provider").asText();
        String action = json.path("action").asText();
        List<SchemaData> schemaData = json.path("schemaData").isMissingNode() ? null
                : objectMapper.convertValue(json.path("schemaData"), new TypeReference<List<SchemaData>>() {
                });
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "UNAUTHORIZED"));
        return relayhook.executeAutomationRequest(requestBody, action, provider, schemaData, user.getRelaytoken(), user.getId());
    }

    public Workflow editWorkflowDetails(WorkflowDataWriteDTO map, Long id, Long userId) {
        Workflow workflow = workflowRepository.findByIdAndUser_Id(id, userId);
        if (workflow == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Workflow not found");
        }
        try {
            objectMapper.updateValue(workflow, map);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid update data");
        }
        return workflowRepository.save(workflow);
    }

    public Page<ScheduleChanges> getScheduledChanges(Pageable pageable, String search, Long userId,
            Long workflowRequestId) {
        Page<ScheduleChanges> scheduleChanges;
        if (search == null || search.isBlank()) {
            scheduleChanges = scheduledChangesRepository.findAllByWorkflowRequestId(workflowRequestId, pageable);
        } else {
            scheduleChanges = scheduledChangesRepository
                    .search(
                            userId, search, pageable);
        }
        return scheduleChanges;
    }

    public ScheduleChanges saveScheduleChanges(Map<String, Object> scheduleMap, Long userId) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "UNAUTHORIZED"));
        ScheduleChanges sc = objectMapper.convertValue(scheduleMap, ScheduleChanges.class);
        sc.setUser(user);
        return scheduledChangesRepository.save(sc);
    }

    public UserIntegrationsCredentials saveUserIntegration(Map<String, Object> integrationDetail, Long userId) {
        Long integrationId = ((Number) integrationDetail.get("integrationId")).longValue();
        SystemIntegrations systemIntegration = systemIntegrationsRepository.findById(integrationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Integration not found"));
        String slug = systemIntegration.getProvider();

        Optional<UserIntegrationsCredentials> existingOpt = userIntegrationsCredentialsRepository
                .findBySlugAndUser_Id(slug, userId);
        UserIntegrationsCredentials credentials;
        if (existingOpt.isPresent()) {
            credentials = existingOpt.get();
            Map<String, String> authDetail = objectMapper.convertValue(
                    integrationDetail.get("authDetail"),
                    new TypeReference<Map<String, String>>() {
                    });
            credentials.setAuthDetail(authDetail);
        } else {
            credentials = objectMapper.convertValue(
                    integrationDetail,
                    UserIntegrationsCredentials.class);
            Users user = usersRepository.findById(userId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not found"));
            credentials.setUser(user);
            Map<String, String> authDetail = objectMapper.convertValue(
                    integrationDetail.get("authDetail"),
                    new TypeReference<Map<String, String>>() {
                    });
            credentials.setSlug(slug);
            credentials.setAuthDetail(authDetail);
        }
        return userIntegrationsCredentialsRepository.save(credentials);
    }

    public Map<String, String> updateUserDetails(Map<String, String> map, Long userId) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        String password = map.get("password");
        String email = map.get("email");
        if (password != null && !password.isEmpty()) {
            user.setPassword(passwordEncoder.encode(password));
        }
        if (email != null && !email.isEmpty()) {
            user.setEmail(email);
        }
        usersRepository.save(user);
        return Map.of("message", "User details updated successfully");
    }

    public Map<String, String> sendNewPassword(Map<String, String> map) {
        String email = map.get("email");
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        String token = jwtUtil.generatePasswordResetConfirmationToken(user.getId(), user.getEmail());
        String resetConfirmationUrl = passwordResetConfirmUrl + "?token="
                + URLEncoder.encode(token, StandardCharsets.UTF_8);

        Map<String, String> response = new HashMap<>();
        String[] emails = new String[] { user.getEmail() };
        mailAbs.sendTemplateMail(emails, "Confirm Password Reset", "password-reset-confirmation",
                Map.of(
                        "name", user.getUsername(),
                        "confirmationUrl", resetConfirmationUrl,
                        "expiryHours", 5));
        response.put("message", "Password reset confirmation email sent successfully");
        return response;
    }

    public Map<String, String> confirmPasswordReset(Map<String, String> map) {
        String token = map.get("token");
        String inputEmail = map.get("email");
        String newPassword = map.get("password");
        String confirmPassword = map.get("confirmPassword");

        if (newPassword == null || newPassword.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password is required");
        }
        if (newPassword.length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Password must be at least 8 characters long");
        }
        if (confirmPassword != null && !confirmPassword.isBlank() && !newPassword.equals(confirmPassword)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }

        jwtUtil.throwErrorOnJwtBlackListedToken(token);
        Claims claims;
        try {
            claims = jwtUtil.parsePasswordResetConfirmationToken(token);
        } catch (ExpiredJwtException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password reset link has expired");
        } catch (JwtException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid password reset link");
        }

        String tokenType = claims.get("type", String.class);
        if (!"PASSWORD_RESET_CONFIRM".equals(tokenType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid password reset link");
        }

        Long userId = claims.get("userId", Long.class);
        String email = claims.getSubject();
        if (inputEmail != null && !inputEmail.isBlank() && !inputEmail.equalsIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email Validation Failed");
        }
        if (userId == null || email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid password reset link");
        }

        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not found"));

        if (!email.equalsIgnoreCase(user.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid password reset link");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        usersRepository.save(user);
        blackListedJWTRepository.save(new BlackListedJWT(null, token));

        String[] emails = new String[] { user.getEmail() };
        mailAbs.sendTemplateMail(emails, "Password Changed Successfully", "reset-password", Map.of(
                "name", user.getUsername(),
                "newPassword", "Your password was updated successfully"));

        return Map.of("message", "Password reset successfully");
    }

    private String generateRandomPassword(int length) {
        SecureRandom random = new SecureRandom();
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$%!&*";
        StringBuilder password = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        return password.toString();
    }

    public Map<String, Object> me(Long userId) {
        Users users = usersRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not Authorized"));
        Long totalWorkflows = workflowRepository.countByUserId(userId);
        String roleKey = users.getRoles() != null && !users.getRoles().isEmpty() ? users.getRoles().get(0) : null;
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("name", users.getUsername());
        userMap.put("email", users.getEmail());
        userMap.put("avatar", users.getAvatar());
        userMap.put("totalWorkflows", totalWorkflows);
        userMap.put("userId", users.getId());
        userMap.put("role", roleKey);
        userMap.put("relaytoken", users.getRelaytoken());
        return userMap;
    }

    public Map<String, Object> getWorkflowStatistics(Long userId, Long workflowId) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Workflow not found"));
        Long numberOfTimesWorkflowExecuted = workflowExecutionRepository.countByWorkflow_Id(workflowId);
        WorkflowExecution workflowExecution = workflowExecutionRepository
                .findTopByWorkflowIdOrderByUpdatedAtDesc(workflowId);
        Long numberOfNodes = (long) workflow.getWorkflowNodesData().size();
        Map<String, Object> workflowDetail = new HashMap<>();
        workflowDetail.put("workflow", workflow);
        workflowDetail.put("name", workflow.getName());
        workflowDetail.put("executionCount", numberOfTimesWorkflowExecuted);
        workflowDetail.put("numberOfNodes", numberOfNodes);
        workflowDetail.put("lastExecutedAt", workflowExecution != null ? workflowExecution.getUpdatedAt() : null);
        workflowDetail.put("triggers", workflow.getTrigger());
        workflowDetail.put("tags", workflow.getTags());
        workflowDetail.put("scheduledAt", workflow.getSchedule());
        return workflowDetail;
    }

    public Workflow updateWorkflow(Long workflowId, Map<String, Object> updates) {
        Workflow existing = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Workflow not found"));
        try {
            objectMapper.updateValue(existing, updates);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid update data");
        }
        return workflowRepository.save(existing);
    }

    public Page<WorkflowExecution> getWorkflowExecution(Long userId, Long workflowId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return workflowExecutionRepository.findByWorkflow_IdAndWorkflow_User_Id(workflowId, userId, pageable);
    }

    public Map<String, Object> getWorkflowLifetimeAnalysis(long workflowId, long userId) {
        Workflow workflow = workflowRepository
                .findByIdAndUserId(workflowId, userId)
                .orElseThrow(() -> new RuntimeException("Workflow not found"));
        List<WorkflowExecution> executions = workflowExecutionRepository.findByWorkflow(workflow);

        int totalExecutions = executions.size();

        if (totalExecutions == 0) {
            return Map.of(
                    "workflowId", workflowId,
                    "totalExecutions", 0);
        }

        LocalDateTime firstExecution = executions.stream()
                .map(WorkflowExecution::getCreatedAt)
                .min(LocalDateTime::compareTo)
                .orElse(null);

        LocalDateTime lastExecution = executions.stream()
                .map(WorkflowExecution::getUpdatedAt)
                .max(LocalDateTime::compareTo)
                .orElse(null);

        List<WorkflowNodeExecution> allNodes = executions.stream()
                .flatMap(ex -> ex.getWorkflowExecutionNodes().stream())
                .toList();

        int totalNodes = allNodes.size();

        long completedNodes = allNodes.stream()
                .filter(n -> n.getStatus() == NodeStatus.COMPLETED)
                .count();

        long failedNodes = allNodes.stream()
                .filter(n -> n.getStatus() == NodeStatus.FAILED)
                .count();

        long runningNodes = allNodes.stream()
                .filter(n -> n.getStatus() == NodeStatus.RUNNING)
                .count();

        int totalRetriesUsed = allNodes.stream()
                .mapToInt(n -> Math.max(0, 3 - n.getRetriesLeft()))
                .sum();

        double avgNodeExecutionTime = allNodes.stream()
                .filter(n -> n.getExecutionTime() != null)
                .mapToLong(WorkflowNodeExecution::getExecutionTime)
                .average()
                .orElse(0);

        Map<String, Long> executionsPerProvider = allNodes.stream()
                .map(WorkflowNodeExecution::getProvider)
                .filter(p -> p != null && !p.isBlank())
                .collect(Collectors.groupingBy(p -> p, Collectors.counting()));

        // Map<Integer, Long> nodesPerLevel = allNodes.stream()
        // .filter(n -> n.getLevel() != null)
        // .collect(Collectors.groupingBy(WorkflowNodeExecution::getLevel,
        // Collectors.counting()));

        double successRate = totalNodes == 0 ? 0 : (completedNodes * 100.0) / totalNodes;

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("workflowId", workflow.getId());
        result.put("name", workflow.getName());
        result.put("isActive", workflow.getIsActive());

        result.put("totalExecutions", totalExecutions);
        result.put("firstExecution", firstExecution);
        result.put("lastExecution", lastExecution);

        result.put("totalNodes", totalNodes);
        result.put("completedNodes", completedNodes);
        result.put("failedNodes", failedNodes);
        result.put("runningNodes", runningNodes);
        result.put("successRate", Math.round(successRate * 100.0) / 100.0);
        result.put("totalRetriesUsed", totalRetriesUsed);
        result.put("avgNodeExecutionTimeMs", avgNodeExecutionTime);

        result.put("totalExecutionPerProvider", executionsPerProvider);
        // result.put("nodesPerLevel", nodesPerLevel);

        result.put("createdAt", workflow.getCreatedAt());
        result.put("updatedAt", workflow.getUpdatedAt());
        return result;
    }

    public List<WorkflowNodeExecution> getExecutedWorkflowNodes(long userId, long executedWorkflowId) {
        return workflowNodeExecutionRepository.findByWorkflowExecution_Id(executedWorkflowId);
    }

    public Workflow getWorkflow(long userId, long workflowId) {
        return workflowRepository.findByIdAndUser_Id(workflowId, userId);
    }

    public Object validateActiveIntegrations(long userId, Set<String> integrationSlugs) {
        List<String> activeIntegrationSlugs = userIntegrationsCredentialsRepository.findSlugsByUserId(userId);
        Set<String> activeIntegrationSlugSet = new HashSet<>(activeIntegrationSlugs);
        List<String> invalidIntegrations = integrationSlugs.stream()
                .filter(slug -> !activeIntegrationSlugSet.contains(slug))
                .toList();
        List<String> validIntegrations = integrationSlugs.stream()
                .filter(activeIntegrationSlugSet::contains)
                .toList();
        return Map.of("invalidIntegrations", invalidIntegrations, "validIntegrations", validIntegrations);
    }

}
