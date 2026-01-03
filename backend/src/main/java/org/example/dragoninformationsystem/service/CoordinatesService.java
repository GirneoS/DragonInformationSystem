package org.example.dragoninformationsystem.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.dragoninformationsystem.model.dto.CoordinatesDto;
import org.example.dragoninformationsystem.model.entity.Coordinates;
import org.example.dragoninformationsystem.repository.CoordinatesRepository;

import java.util.List;

@ApplicationScoped
public class CoordinatesService {
    @Inject
    private CoordinatesRepository  coordinatesRepository;
    public CoordinatesDto update(Coordinates coordinates){
        return null;
    }
    public CoordinatesDto create(Coordinates coordinates) {
        Coordinates created = coordinatesRepository.save(coordinates);
        return new CoordinatesDto(
                created.getId(),
                created.getX(),
                created.getY()
        );
    }
    public List<CoordinatesDto> getAll() {
        List<Coordinates> coordinatesList = coordinatesRepository.findAll();
        return coordinatesList.stream()
                .map(c -> new CoordinatesDto(
                        c.getId(),
                        c.getX(),
                        c.getY()
                ))
                .toList();
    }
}
