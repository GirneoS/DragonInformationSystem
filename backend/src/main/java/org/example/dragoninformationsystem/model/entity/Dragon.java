package org.example.dragoninformationsystem.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.dragoninformationsystem.model.dto.DragonCreateDTO;
import org.example.dragoninformationsystem.model.enums.Color;
import org.example.dragoninformationsystem.model.enums.DragonCharacter;
import org.example.dragoninformationsystem.model.enums.DragonType;

@Entity
@Table(name = "dragons")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Dragon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    @NotBlank(message = "Name cannot be blank")
    private String name;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coordinates_id")
    @NotNull(message = "Coordinates cannot be null")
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
    @Enumerated(EnumType.STRING)
    @Column(name = "dragon_character", nullable = false)
    @NotNull(message = "Character cannot be null")
    private DragonCharacter character;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "head_id")
    private DragonHead head;

    public Dragon(
            DragonCreateDTO dto,
            Coordinates coordinates,
            DragonCave cave,
            Person killer,
            DragonHead head
    ) {
        this.id = dto.id();
        this.name = dto.name();
        this.coordinates = coordinates;
        this.creationDate = dto.creationDate();
        this.cave = cave;
        this.killer = killer;
        this.age = dto.age();
        this.color = dto.color() == null || dto.color().isEmpty() ? null : Color.valueOf(dto.color());
        this.type = dto.type() == null || dto.type().isEmpty() ? null : DragonType.valueOf(dto.type());
        this.character = dto.character();
        this.head = head;
    }
}
