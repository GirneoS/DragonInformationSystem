package org.example.dragoninformationsystem.repository;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import org.example.dragoninformationsystem.model.entity.Person;

import java.util.List;

@ApplicationScoped
public class PersonRepository extends BaseRepository<Person, Long> {
    public PersonRepository() {
    }

    @PostConstruct
    public void init() {
        this.setEntityClass(Person.class);
    }
}
