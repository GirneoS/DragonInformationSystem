package org.example.dragoninformationsystem.model.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.example.dragoninformationsystem.model.enums.Color;
import org.example.dragoninformationsystem.model.enums.Country;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "persons")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Person implements Dragonable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    @NotBlank(message = "Name cannot be blank")
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(name = "eye_color", nullable = false)
    @NotNull(message = "Eye color cannot be null")
    private Color eyeColor;
    @Enumerated(EnumType.STRING)
    @Column(name = "hair_color")
    private Color hairColor;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;
    @Column(name = "birthday")
    private LocalDateTime birthday;
    @Positive(message = "Height must be positive")
    private double height;
    @Enumerated(EnumType.STRING)
    private Country nationality;
    @OneToMany(mappedBy = "killer", orphanRemoval = true)
    @ToString.Exclude
    @JsonIgnore
    private List<Dragon> dragons;
}
