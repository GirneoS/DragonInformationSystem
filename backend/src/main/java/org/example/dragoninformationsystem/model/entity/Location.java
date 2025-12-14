package org.example.dragoninformationsystem.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "locations")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "location_x", nullable = false)
    @NotNull
    private  Double x;
    @Column(name = "location_y")
    private float y;
    @Column(name = "location_z")
    private float z;
}
