package org.example.dragoninformationsystem.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.example.dragoninformationsystem.model.Person;

import java.util.List;

@ApplicationScoped
public class PersonRepository extends BaseRepository<Person, Long> {

    @Inject
    public PersonRepository(EntityManager entityManager) {
        super(Person.class);
        this.entityManager = entityManager;
    }

    public List<Person> findByName(String name) {
        return entityManager.createQuery(
                "SELECT p FROM Person p WHERE LOWER(p.name) = LOWER(:name)", Person.class)
                .setParameter("name", name)
                .getResultList();
    }

    public List<Person> findByNationality(String nationality) {
        return entityManager.createQuery(
                "SELECT p FROM Person p WHERE p.nationality = :nationality", Person.class)
                .setParameter("nationality", nationality)
                .getResultList();
    }
}
