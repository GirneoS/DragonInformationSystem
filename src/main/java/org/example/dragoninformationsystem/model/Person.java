package org.example.dragoninformationsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.dragoninformationsystem.model.enums.Color;
import org.example.dragoninformationsystem.model.enums.Country;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "persons")
public class Person {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Name cannot be blank")
    @Column(nullable = false)
    private String name;
    
    @NotNull(message = "Eye color cannot be null")
    @Enumerated(EnumType.STRING)
    @Column(name = "eye_color", nullable = false)
    private Color eyeColor;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "hair_color")
    private Color hairColor;
    
    @Embedded
    private Location location;
    
    @Column(name = "birthday")
    private LocalDateTime birthday;
    
    @Positive(message = "Height must be positive")
    private double height;
    
    @Enumerated(EnumType.STRING)
    private Country nationality;
}
