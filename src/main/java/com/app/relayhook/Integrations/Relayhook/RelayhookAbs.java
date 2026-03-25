package com.app.relayhook.Integrations.Relayhook;

import java.util.List;
import java.util.Map;

import com.app.relayhook.Models.Workflow;
import com.app.relayhook.Models.WorkflowNodeExecution;
import com.app.relayhook.Models.WorkflowNodes.SchemaData;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public interface RelayhookAbs {

    abstract public JsonNode getProvidersMetaData(List<String> providersList);
    abstract public JsonNode executeAutomationRequest(JsonNode map, String action, String provider, List<SchemaData> schemaData, String relaytoken, WorkflowNodeExecution workflowNodeExecution, Long userId);
    abstract public JsonNode executeAutomationRequest(JsonNode map, String action, String provider, List<SchemaData> schemaData, String relaytoken, Long userId);

}
