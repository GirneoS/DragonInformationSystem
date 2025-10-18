package org.example.dragoninformationsystem.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.example.dragoninformationsystem.exception.ResourceNotFoundException;
import org.example.dragoninformationsystem.model.DragonCave;
import org.example.dragoninformationsystem.repository.DragonCaveRepository;
import org.example.dragoninformationsystem.repository.DragonRepository;

import java.util.List;

@ApplicationScoped
public class DragonCaveService {

    @Inject
    DragonCaveRepository dragonCaveRepository;

    @Inject
    DragonRepository dragonRepository;

    @Transactional
    public DragonCave createDragonCave(DragonCave cave) {
        return dragonCaveRepository.save(cave);
    }

    @Transactional
    public DragonCave updateDragonCave(Long id, DragonCave caveDetails) {
        DragonCave cave = dragonCaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DragonCave not found with id: " + id));

        cave.setDepth(caveDetails.getDepth());
        return dragonCaveRepository.update(cave);
    }

    @Transactional
    public void deleteDragonCave(Long id) {
        // Check if cave is referenced by any dragon
        if (dragonRepository.countByCaveId(id) > 0) {
            throw new IllegalStateException("Cannot delete cave as it is referenced by one or more dragons");
        }
        
        DragonCave cave = dragonCaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DragonCave not found with id: " + id));
        dragonCaveRepository.delete(cave);
    }

    public DragonCave getDragonCaveById(Long id) {
        return dragonCaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DragonCave not found with id: " + id));
    }

    public List<DragonCave> getAllDragonCaves() {
        return dragonCaveRepository.findAll();
    }

    public List<DragonCave> findCavesDeeperThan(Long minDepth) {
        return dragonCaveRepository.findByDepthGreaterThan(minDepth);
    }

    public List<DragonCave> findDeepestCaves(int limit) {
        return dragonCaveRepository.findDeepestCaves(limit);
    }
}
