package org.example.dragoninformationsystem.model.dto;

import org.example.dragoninformationsystem.UploadedUniqueName;

@UploadedUniqueName
public record UploadRequest(
        String username,
        DragonCreateDTO[] dragons
) {
}
