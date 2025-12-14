package org.example.dragoninformationsystem.repository;

import jakarta.annotation.PostConstruct;
import org.example.dragoninformationsystem.model.entity.Coordinates;

public class CoordinatesRepository extends BaseRepository<Coordinates, Long> {
    public CoordinatesRepository() {
    }

    @PostConstruct
    public void init() {
        setEntityClass(Coordinates.class);
    }
}
