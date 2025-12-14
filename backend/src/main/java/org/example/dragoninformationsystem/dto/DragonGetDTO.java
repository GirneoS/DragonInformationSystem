package org.example.dragoninformationsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.example.dragoninformationsystem.model.entity.Dragon;
import org.example.dragoninformationsystem.model.enums.Color;
import org.example.dragoninformationsystem.model.enums.DragonCharacter;
import org.example.dragoninformationsystem.model.enums.DragonType;

import java.time.LocalDate;

public record DragonGetDTO(
        Long id,
        @NotBlank(message = "Name cannot be empty")
        String name,
        @NotNull(message = "Coordinates cannot be null")
        CoordinatesDto coordinates,
        LocalDate creationDate,
        DragonCaveDto cave,
        PersonDto killer,
        @Positive(message = "Age must be greater than 0")
        long age,
        Color color,
        DragonType type,
        @NotNull(message = "Character cannot be null")
        DragonCharacter character,
        DragonHeadDto head
) {
        public DragonGetDTO(Dragon dragon, DragonCreateDTO dto) {
                this(
                        dragon.getId(),
                        dto.name(),
                        dto.coordinates(),
                        dto.creationDate(),
                        dto.cave(),
                        dto.killer(),
                        dto.age(),
                        dto.color(),
                        dto.type(),
                        dto.character(),
                        dto.head()
                );
        }
}
