package org.example.dragoninformationsystem.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.example.dragoninformationsystem.model.DragonCave;

import java.util.List;

@ApplicationScoped
public class DragonCaveRepository extends BaseRepository<DragonCave, Long> {

    @Inject
    public DragonCaveRepository(EntityManager entityManager) {
        super(DragonCave.class);
        this.entityManager = entityManager;
    }

    public List<DragonCave> findByDepthGreaterThan(Long minDepth) {
        return entityManager.createQuery(
                "SELECT c FROM DragonCave c WHERE c.depth > :minDepth", DragonCave.class)
                .setParameter("minDepth", minDepth)
                .getResultList();
    }

    public List<DragonCave> findDeepestCaves(int limit) {
        return entityManager.createQuery(
                "SELECT c FROM DragonCave c ORDER BY c.depth DESC", DragonCave.class)
                .setMaxResults(limit)
                .getResultList();
    }
}
