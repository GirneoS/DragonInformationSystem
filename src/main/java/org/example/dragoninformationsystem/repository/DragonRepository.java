package org.example.dragoninformationsystem.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.example.dragoninformationsystem.model.*;
import org.example.dragoninformationsystem.model.enums.Color;
import org.example.dragoninformationsystem.model.enums.DragonCharacter;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class DragonRepository extends BaseRepository<Dragon, Long> {

    @Inject
    public DragonRepository(EntityManager entityManager) {
        super(Dragon.class);
        this.entityManager = entityManager;
    }
    
    public long countByKillerId(Long killerId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Dragon> dragon = cq.from(Dragon.class);
        
        cq.select(cb.count(dragon));
        cq.where(cb.equal(dragon.get("killer").get("id"), killerId));
        
        return entityManager.createQuery(cq).getSingleResult();
    }

    public long countByCaveId(Long caveId) {
        return entityManager.createQuery(
                        "SELECT COUNT(d) FROM Dragon d WHERE d.cave.id = :caveId", Long.class)
                .setParameter("caveId", caveId)
                .getSingleResult();
    }

    public List<Dragon> findByNameContaining(String nameSubstring) {
        return entityManager.createQuery(
                "SELECT d FROM Dragon d WHERE LOWER(d.name) LIKE LOWER(:name)", Dragon.class)
                .setParameter("name", "%" + nameSubstring + "%")
                .getResultList();
    }

    public List<Dragon> findByColor(Color color) {
        return entityManager.createQuery(
                "SELECT d FROM Dragon d WHERE d.color = :color", Dragon.class)
                .setParameter("color", color)
                .getResultList();
    }

    public List<DragonCharacter> findUniqueDragonCharacters() {
        return entityManager.createQuery(
                "SELECT DISTINCT d.character FROM Dragon d", DragonCharacter.class)
                .getResultList();
    }

    public Optional<Dragon> findDragonWithDeepestCave() {
        return entityManager.createQuery(
                "SELECT d FROM Dragon d WHERE d.cave.depth = (SELECT MAX(c.depth) FROM DragonCave c)", 
                Dragon.class)
                .setMaxResults(1)
                .getResultStream()
                .findFirst();
    }

    public List<Dragon> findAllPaginated(int page, int size, String sortBy, String sortOrder) {
        String jpql = "SELECT d FROM Dragon d";
        
        if (sortBy != null && !sortBy.isEmpty()) {
            jpql += " ORDER BY d." + sortBy;
            if ("desc".equalsIgnoreCase(sortOrder)) {
                jpql += " DESC";
            } else {
                jpql += " ASC";
            }
        }
        
        TypedQuery<Dragon> query = entityManager.createQuery(jpql, Dragon.class);
        query.setFirstResult((page - 1) * size);
        query.setMaxResults(size);
        
        return query.getResultList();
    }
}
