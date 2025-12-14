package org.example.dragoninformationsystem.repository;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import org.example.dragoninformationsystem.model.entity.DragonCave;

import java.util.List;

@ApplicationScoped
public class DragonCaveRepository extends BaseRepository<DragonCave, Long> {
    public DragonCaveRepository() {
    }

    @PostConstruct
    public void init() {
        setEntityClass(DragonCave.class);
    }
}
