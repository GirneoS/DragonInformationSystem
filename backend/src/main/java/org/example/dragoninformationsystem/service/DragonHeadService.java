package org.example.dragoninformationsystem.service;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.dragoninformationsystem.model.dto.DragonHeadDto;
import org.example.dragoninformationsystem.model.entity.DragonHead;
import org.example.dragoninformationsystem.repository.DragonHeadRepository;

import java.util.List;

@ApplicationScoped
public class DragonHeadService {
    @Inject
    private DragonHeadRepository headRepository;

    public List<DragonHeadDto> getAllHeads() {
        List<DragonHead> heads = headRepository.findAll();
        return heads.stream()
                .map(h -> new DragonHeadDto(
                        h.getId(),
                        h.getSize(),
                        h.getEyesCount(),
                        h.getToothCount()
                )).toList();
    }
}
