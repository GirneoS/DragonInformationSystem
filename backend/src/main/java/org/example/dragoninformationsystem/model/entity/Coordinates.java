package org.example.dragoninformationsystem.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "coordinates")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Coordinates implements Dragonable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "x_coordinate")
    private int x;
    @Column(name = "y_coordinate")
    @Max(value = 399L, message = "Y coordinate must be less than or equal to 399")
    @NotNull(message = "Y coordinate cannot be null")
    private Long y;
    @OneToMany(mappedBy = "coordinates", fetch = FetchType.LAZY, orphanRemoval = true)
    @ToString.Exclude
    @JsonIgnore
    private List<Dragon> dragons;
 }