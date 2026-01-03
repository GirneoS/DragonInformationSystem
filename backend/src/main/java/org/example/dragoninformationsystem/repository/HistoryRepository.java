package org.example.dragoninformationsystem.repository;

import jakarta.annotation.PostConstruct;
import org.example.dragoninformationsystem.model.entity.Operation;

public class HistoryRepository extends BaseRepository<Operation, Long>{

    @PostConstruct
    public void init() {
        setEntityClass(Operation.class);
    }
}
