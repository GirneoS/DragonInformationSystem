package org.example.dragoninformationsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.dragoninformationsystem.model.enums.Color;
import org.example.dragoninformationsystem.model.enums.DragonCharacter;
import org.example.dragoninformationsystem.model.enums.DragonType;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "dragons")
public class Dragon {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Positive(message = "ID must be greater than 0")
    private Long id;
    
    @NotBlank(message = "Name cannot be blank")
    @Column(nullable = false)
    private String name;
    
    @NotNull(message = "Coordinates cannot be null")
    @Embedded
    private Coordinates coordinates;
    
    @Column(name = "creation_date", nullable = false, updatable = false)
    private LocalDate creationDate = LocalDate.now();
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cave_id")
    private DragonCave cave;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "killer_id")
    private Person killer;
    
    @Positive(message = "Age must be greater than 0")
    private long age;
    
    @Enumerated(EnumType.STRING)
    private Color color;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "dragon_type")
    private DragonType type;
    
    @NotNull(message = "Character cannot be null")
    @Enumerated(EnumType.STRING)
    @Column(name = "dragon_character", nullable = false)
    private DragonCharacter character;
    
    @Embedded
    private DragonHead head;
    
    @PrePersist
    protected void onCreate() {
        if (creationDate == null) {
            creationDate = LocalDate.now();
        }
    }
}
