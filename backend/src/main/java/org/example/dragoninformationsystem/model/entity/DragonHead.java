package org.example.dragoninformationsystem.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Entity
@Table(name = "dragon_heads")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DragonHead implements Dragonable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "head_size", nullable = false)
    private Float size;
    @Column(name = "eyes_count")
    private float eyesCount;
    @Column(name = "tooth_count")
    private double toothCount;
    @OneToMany(mappedBy = "head", fetch = FetchType.LAZY, orphanRemoval = true)
    @ToString.Exclude
    @JsonIgnore
    private List<Dragon> dragons;
}