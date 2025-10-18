package org.example.dragoninformationsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class Coordinates {
    
    @Column(name = "x_coordinate")
    private int x;
    
    @Column(name = "y_coordinate")
    @NotNull(message = "Y coordinate cannot be null")
    @Max(value = 399, message = "Y coordinate must be less than or equal to 399")
    private Long y;
}
