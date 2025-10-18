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
@Table(name = "dragon_heads")
public class DragonHead {
    
    @Column(name = "head_size")
    @NotNull(message = "Head size cannot be null")
    private Float size;
    
    @Column(name = "eyes_count")
    private float eyesCount;
    
    @Column(name = "tooth_count")
    private double toothCount;
}
