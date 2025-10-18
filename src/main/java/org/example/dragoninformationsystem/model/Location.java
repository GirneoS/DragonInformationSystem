package org.example.dragoninformationsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class Location {
    
    @Column(name = "location_x")
    @NotNull(message = "X coordinate cannot be null")
    private Double x;
    
    @Column(name = "location_y")
    private float y;
    
    @Column(name = "location_z")
    private float z;
}
