package com.taskflow.engine;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public class ExecutionContext {

    private final ObjectMapper objectMapper;
    private final ObjectNode data;
    private final Map<String, Object> variables;

    public ExecutionContext(ObjectMapper objectMapper, String initialPayload) {
        this.objectMapper = objectMapper;
        this.data = parsePayload(initialPayload);
        this.variables = new HashMap<>();
    }

    private ObjectNode parsePayload(String payload) {
        if (payload == null || payload.isBlank()) {
            return objectMapper.createObjectNode();
        }
        try {
            JsonNode node = objectMapper.readTree(payload);
            if (node.isObject()) {
                return (ObjectNode) node;
            }
            ObjectNode wrapper = objectMapper.createObjectNode();
            wrapper.set("value", node);
            return wrapper;
        } catch (JsonProcessingException e) {
            ObjectNode wrapper = objectMapper.createObjectNode();
            wrapper.put("rawPayload", payload);
            return wrapper;
        }
    }

    public void setVariable(String key, Object value) {
        variables.put(key, value);
        if (value instanceof String str) {
            data.put(key, str);
        } else if (value instanceof Number num) {
            data.put(key, num.doubleValue());
        } else if (value instanceof Boolean bool) {
            data.put(key, bool);
        }
    }

    public String toJson() {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
