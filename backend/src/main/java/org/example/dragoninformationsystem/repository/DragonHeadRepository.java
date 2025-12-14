package org.example.dragoninformationsystem.repository;

import jakarta.annotation.PostConstruct;
import org.example.dragoninformationsystem.model.entity.DragonHead;

public class DragonHeadRepository extends BaseRepository<DragonHead, Long> {
    public DragonHeadRepository() {
    }

    @PostConstruct
    public void init() {
        setEntityClass(DragonHead.class);
    }
}
