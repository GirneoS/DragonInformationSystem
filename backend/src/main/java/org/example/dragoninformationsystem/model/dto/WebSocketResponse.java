package org.example.dragoninformationsystem.model.dto;

public record WebSocketResponse(
        boolean success,
        String message,
        Object data,
        String type,
        String requestId
) {
}
