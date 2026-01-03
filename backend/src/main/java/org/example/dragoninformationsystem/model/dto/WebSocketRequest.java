package org.example.dragoninformationsystem.model.dto;

import java.util.Map;

public record WebSocketRequest(
        String action,
        Map<String, Object> data,
        String requestId
) {
}
