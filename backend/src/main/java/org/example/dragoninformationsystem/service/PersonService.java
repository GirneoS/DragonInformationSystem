package org.example.dragoninformationsystem.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.example.dragoninformationsystem.model.dto.LocationDto;
import org.example.dragoninformationsystem.model.dto.PersonDto;
import org.example.dragoninformationsystem.exception.ResourceNotFoundException;
import org.example.dragoninformationsystem.model.entity.Location;
import org.example.dragoninformationsystem.model.entity.Person;
import org.example.dragoninformationsystem.model.enums.Color;
import org.example.dragoninformationsystem.repository.DragonRepository;
import org.example.dragoninformationsystem.repository.LocationRepository;
import org.example.dragoninformationsystem.repository.PersonRepository;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class PersonService {
    @Inject
    private PersonRepository personRepository;
    @Inject
    private DragonRepository dragonRepository;
    @Inject
    private LocationRepository locationRepository;

    public PersonService() {
    }

    @Transactional
    public Person createPerson(Person person) {
        if(person.getLocation().getId() == null){
            locationRepository.save(person.getLocation());
        } else {
            person.setLocation(locationRepository.findById(person.getLocation().getId())
                    .orElseThrow(() -> new RuntimeException("Cannot find Location for creating Person")));
        }
        return this.personRepository.save(person);
    }

    @Transactional
    public boolean createKillersTeam(List<PersonDto> killers) {
        for(PersonDto killer: killers) {
            Location location = null;
            if(killer.location() != null && killer.location().id() != null)
                location = locationRepository.findById(killer.location().id())
                        .orElse(null);
            else if(killer.location() != null)
                location = locationRepository.save(new Location(
                        null,
                        killer.location().x(),
                        killer.location().y(),
                        killer.location().z()
                ));
            personRepository.save(new Person(
                    null,
                    killer.name(),
                    killer.eyeColor(),
                    killer.hairColor() == null || killer.hairColor().isEmpty() ? null : Color.valueOf(killer.hairColor()),
                    location,
                    killer.birthday(),
                    killer.height(),
                    killer.nationality(),
                    new ArrayList<>()
            ));
        }
        return true;
    }

    @Transactional
    public Person updatePerson(Long id, Person personDetails) {
        Person person = this.personRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Person not found with id: " + id));
        person.setName(personDetails.getName());
        person.setEyeColor(personDetails.getEyeColor());
        person.setHairColor(personDetails.getHairColor());
        person.setLocation(personDetails.getLocation());
        person.setBirthday(personDetails.getBirthday());
        person.setHeight(personDetails.getHeight());
        person.setNationality(personDetails.getNationality());
        return this.personRepository.update(person);
    }

    @Transactional
    public void deletePerson(Long id) {
        if (this.dragonRepository.countByKillerId(id) > 0L) {
            throw new IllegalStateException("Cannot delete person as they are referenced as a killer");
        } else {
            Person person = this.personRepository.findById(id).orElseThrow(
                    () -> new ResourceNotFoundException("Person not found with id: " + id));
            this.personRepository.delete(person);
        }
    }

    @Transactional
    public Person getPersonById(Long id) {
        return this.personRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Person not found with id: " + id));
    }

    @Transactional
    public List<PersonDto> getAllPersons() {
        return personRepository.findAll().stream()
                .map(PersonService::PersonToDto)
                .toList();
    }

    private static PersonDto PersonToDto(Person person) {
        return new PersonDto(
                person.getId(),
                person.getName(),
                person.getEyeColor(),
                person.getHairColor() == null ? "" : person.getHairColor().toString(),
                person.getLocation() == null ? null : new LocationDto(
                        person.getLocation().getId(),
                        person.getLocation().getX(),
                        person.getLocation().getY(),
                        person.getLocation().getZ()
                ),
                person.getBirthday(),
                person.getHeight(),
                person.getNationality()
        );
    }
}
