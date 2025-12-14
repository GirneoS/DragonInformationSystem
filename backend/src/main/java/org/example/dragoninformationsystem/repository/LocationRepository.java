package org.example.dragoninformationsystem.repository;

import jakarta.annotation.PostConstruct;
import org.example.dragoninformationsystem.model.entity.Location;

public class LocationRepository extends BaseRepository<Location, Long> {
    public LocationRepository() {
    }

    @PostConstruct
    public void init() {
        setEntityClass(Location.class);
    }
}
