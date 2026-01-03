package org.example.dragoninformationsystem.model.dto;

import org.example.dragoninformationsystem.model.enums.Color;
import org.example.dragoninformationsystem.model.enums.Country;

import java.time.LocalDateTime;

public record PersonDto(
        Long id,
        String name,
        Color eyeColor,
        String hairColor,
        LocationDto location,
        LocalDateTime birthday,
        Double height,
        Country nationality
) {
}
