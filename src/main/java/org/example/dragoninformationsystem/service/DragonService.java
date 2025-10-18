package org.example.dragoninformationsystem.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.example.dragoninformationsystem.dto.GetAllRequest;
import org.example.dragoninformationsystem.exception.ResourceNotFoundException;
import org.example.dragoninformationsystem.model.*;
import org.example.dragoninformationsystem.model.enums.Color;
import org.example.dragoninformationsystem.model.enums.DragonCharacter;
import org.example.dragoninformationsystem.repository.DragonCaveRepository;
import org.example.dragoninformationsystem.repository.DragonRepository;
import org.example.dragoninformationsystem.repository.PersonRepository;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class DragonService {

    @Inject
    DragonRepository dragonRepository;

    @Inject
    PersonRepository personRepository;

    @Inject
    DragonCaveRepository dragonCaveRepository;

    @Transactional
    public Dragon createDragon(Dragon dragon) {
        // Handle relationships
        if (dragon.getCave() != null && dragon.getCave().getId() != null) {
            DragonCave cave = dragonCaveRepository.findById(dragon.getCave().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("DragonCave not found with id: " + dragon.getCave().getId()));
            dragon.setCave(cave);
        }

        if (dragon.getKiller() != null && dragon.getKiller().getId() != null) {
            Person killer = personRepository.findById(dragon.getKiller().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Person not found with id: " + dragon.getKiller().getId()));
            dragon.setKiller(killer);
        }

        return dragonRepository.save(dragon);
    }

    @Transactional
    public Dragon updateDragon(Long id, Dragon dragonDetails) {
        Dragon dragon = dragonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dragon not found with id: " + id));

        // Update fields
        dragon.setName(dragonDetails.getName());
        dragon.setCoordinates(dragonDetails.getCoordinates());
        dragon.setAge(dragonDetails.getAge());
        dragon.setColor(dragonDetails.getColor());
        dragon.setType(dragonDetails.getType());
        dragon.setCharacter(dragonDetails.getCharacter());
        dragon.setHead(dragonDetails.getHead());

        // Update relationships if provided
        if (dragonDetails.getCave() != null) {
            if (dragonDetails.getCave().getId() != null) {
                DragonCave cave = dragonCaveRepository.findById(dragonDetails.getCave().getId())
                        .orElseThrow(() -> new ResourceNotFoundException("DragonCave not found with id: " + dragonDetails.getCave().getId()));
                dragon.setCave(cave);
            } else {
                dragon.setCave(null);
            }
        }

        if (dragonDetails.getKiller() != null) {
            if (dragonDetails.getKiller().getId() != null) {
                Person killer = personRepository.findById(dragonDetails.getKiller().getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Person not found with id: " + dragonDetails.getKiller().getId()));
                dragon.setKiller(killer);
            } else {
                dragon.setKiller(null);
            }
        }

        return dragonRepository.update(dragon);
    }

    @Transactional
    public void deleteDragon(Long id) {
        Dragon dragon = dragonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dragon not found with id: " + id));
        dragonRepository.delete(dragon);
    }

    public Dragon getDragonById(Long id) {
        return dragonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dragon not found with id: " + id));
    }

    public List<Dragon> getAllDragons(GetAllRequest request) {
        return dragonRepository.findAllPaginated(request.page(), request.size(), request.sortBy(), request.sortOrder());
    }

    @Transactional
    public void deleteDragonsByColor(Color color) {
        List<Dragon> dragons = dragonRepository.findByColor(color);
        dragons.forEach(dragonRepository::delete);
    }

    public List<Dragon> findDragonsByNameContaining(String nameSubstring) {
        return dragonRepository.findByNameContaining(nameSubstring);
    }

    public List<DragonCharacter> getUniqueDragonCharacters() {
        return dragonRepository.findUniqueDragonCharacters();
    }

    public Optional<Dragon> findDragonWithDeepestCave() {
        return dragonRepository.findDragonWithDeepestCave();
    }
}
