package org.example.dragoninformationsystem.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Setter;
import org.example.dragoninformationsystem.UniqueName;
import org.example.dragoninformationsystem.model.enums.DragonCharacter;

import java.time.LocalDate;

public record DragonCreateDTO(
        @Setter
        Long id,
        @NotBlank(message = "Name cannot be empty")
        @UniqueName
        String name,
        @NotNull(message = "Coordinates cannot be null")
        CoordinatesDto coordinates,
        LocalDate creationDate,
        DragonCaveDto cave,
        PersonDto killer,
        @Positive(message = "Age must be greater than 0")
        long age,
        String color,
        String type,
        @NotNull(message = "Character cannot be null")
        DragonCharacter character,
        DragonHeadDto head
) {
}
