package org.example.dragoninformationsystem.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.dragoninformationsystem.model.enums.OperationStatus;

@Entity
@Table(name = "operations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Operation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private OperationStatus status;
    @ManyToOne
    private User user;
    @Column(name = "number_of_uploaded_entities")
    private int numberOfUploadedEntities;
}
