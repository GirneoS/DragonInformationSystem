package org.example.dragoninformationsystem.model.dto;

import org.example.dragoninformationsystem.model.enums.OperationStatus;

public record OperationDto(
        long id,
        OperationStatus status,
        String username,
        int numberOfUploadedEntities
) {
}
