package org.example.dragoninformationsystem.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.example.dragoninformationsystem.exception.ResourceNotFoundException;
import org.example.dragoninformationsystem.model.Person;
import org.example.dragoninformationsystem.repository.DragonRepository;
import org.example.dragoninformationsystem.repository.PersonRepository;

import java.util.List;

@ApplicationScoped
public class PersonService {

    @Inject
    PersonRepository personRepository;

    @Inject
    DragonRepository dragonRepository;

    @Transactional
    public Person createPerson(Person person) {
        return personRepository.save(person);
    }

    @Transactional
    public Person updatePerson(Long id, Person personDetails) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found with id: " + id));

        // Update fields
        person.setName(personDetails.getName());
        person.setEyeColor(personDetails.getEyeColor());
        person.setHairColor(personDetails.getHairColor());
        person.setLocation(personDetails.getLocation());
        person.setBirthday(personDetails.getBirthday());
        person.setHeight(personDetails.getHeight());
        person.setNationality(personDetails.getNationality());

        return personRepository.update(person);
    }

    @Transactional
    public void deletePerson(Long id) {
        // Check if person is referenced as a killer
        if (dragonRepository.countByKillerId(id) > 0) {
            throw new IllegalStateException("Cannot delete person as they are referenced as a killer");
        }
        
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found with id: " + id));
        personRepository.delete(person);
    }

    public Person getPersonById(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found with id: " + id));
    }

    public List<Person> getAllPersons() {
        return personRepository.findAll();
    }

    public List<Person> findByName(String name) {
        return personRepository.findByName(name);
    }

    public List<Person> findByNationality(String nationality) {
        return personRepository.findByNationality(nationality);
    }
}
