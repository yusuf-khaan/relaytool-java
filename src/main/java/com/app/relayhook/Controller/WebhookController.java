package com.app.relayhook.Controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.app.relayhook.Models.Workflow;
import com.app.relayhook.Repository.WorkflowRepository;
import com.app.relayhook.Service.WebhookService;
import com.app.relayhook.Service.WorkflowExecutorService;
import com.app.relayhook.Utils.Utils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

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

    @PostMapping("hook/{workflowId}")
    public Object createExecutionOfWorkflow(
            @RequestPart(required = false) JsonNode requestData, // JSON part
            @RequestPart(required = false) MultipartFile file, // file part
            @RequestHeader(value = "RelayToken", required = true) String relayToken,
            @PathVariable Long workflowId) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Workflow not found"));
        if (file != null && !file.isEmpty()) {
            List<Map<String, Object>> fileData = Utils.fileToJson(file);
            JsonNode jsonData = objectMapper.valueToTree(fileData);
            return workflowExecutorService.executeAndPersistWorkflow(workflow, jsonData, relayToken);
        }
        return workflowExecutorService.executeAndPersistWorkflow(workflow, requestData, relayToken);
    }

}
