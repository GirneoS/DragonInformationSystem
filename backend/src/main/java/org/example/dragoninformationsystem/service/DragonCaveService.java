package org.example.dragoninformationsystem.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.dragoninformationsystem.dto.DragonCaveDto;
import org.example.dragoninformationsystem.model.entity.DragonCave;
import org.example.dragoninformationsystem.repository.DragonCaveRepository;

import java.util.List;

@ApplicationScoped
public class DragonCaveService {
    @Inject
    DragonCaveRepository dragonCaveRepository;
    public List<DragonCaveDto> getAllCaves() {
        return dragonCaveRepository.findAll().stream()
                .map(c -> new DragonCaveDto(
                        c.getId(),
                        c.getDepth()
                ))
                .toList();
    }

}
