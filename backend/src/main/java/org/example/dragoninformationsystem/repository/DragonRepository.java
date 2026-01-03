package org.example.dragoninformationsystem.repository;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.example.dragoninformationsystem.model.entity.*;
import org.example.dragoninformationsystem.model.enums.Color;
import org.example.dragoninformationsystem.model.enums.DragonCharacter;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class DragonRepository extends BaseRepository<Dragon, Long> {
    public DragonRepository() {
    }

    @PostConstruct
    public void init() {
        setEntityClass(Dragon.class);
    }

    public long countByKillerId(Long killerId) {
        CriteriaBuilder cb = this.entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Dragon> dragon = cq.from(Dragon.class);
        cq.select(cb.count(dragon));
        cq.where(cb.equal(dragon.get("killer").get("id"), killerId));
        return this.entityManager.createQuery(cq).getSingleResult();
    }

    public List<Dragon> findByColor(Color color) {
        return this.entityManager.createQuery("SELECT d FROM Dragon d WHERE d.color = :color", Dragon.class).setParameter("color", color).getResultList();
    }

    public List<Dragon> findAllPaginated() {
        String jpql = "SELECT d FROM Dragon d ORDER BY d.id";
        return this.entityManager.createQuery(jpql, Dragon.class)
                .getResultList();
    }

    public List<Dragon> findAllByCoordinatesId(Long coordinatesId) {
        String jpql = "SELECT d FROM Dragon d WHERE d.coordinates.id = :coordId";
        return this.entityManager.createQuery(jpql, Dragon.class)
                .setParameter("coordId", coordinatesId)
                .getResultList();
    }

    public List<Dragon> findAllByCaveId(Long caveId) {
        String jpql = "SELECT d FROM Dragon d WHERE d.cave.id = :caveId";
        return this.entityManager.createQuery(jpql, Dragon.class)
                .setParameter("caveId", caveId)
                .getResultList();
    }

    public List<Dragon> findAllByKillerId(Long killerId) {
        String jpql = "SELECT d FROM Dragon d WHERE d.killer.id = :killerId";
        return this.entityManager.createQuery(jpql, Dragon.class)
                .setParameter("killerId", killerId)
                .getResultList();
    }

    public List<Dragon> findAllByHeadId(Long headId) {
        String jpql = "SELECT d FROM Dragon d WHERE d.head.id = :headId";
        return this.entityManager.createQuery(jpql, Dragon.class)
                .setParameter("headId", headId)
                .getResultList();
    }

    public boolean isNameUnique(String name) {
        return entityManager.createQuery("SELECT COUNT(d) FROM Dragon d WHERE d.name = :name", Long.class)
                .setParameter("name", name)
                .getSingleResult() == 0;
    }
}
