package org.example.dragoninformationsystem.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.example.dragoninformationsystem.dto.*;
import org.example.dragoninformationsystem.exception.ResourceNotFoundException;
import org.example.dragoninformationsystem.model.entity.*;
import org.example.dragoninformationsystem.model.enums.Color;
import org.example.dragoninformationsystem.repository.*;

import java.util.*;

@ApplicationScoped
public class DragonService {
    @Inject
    DragonRepository dragonRepository;
    @Inject
    PersonRepository personRepository;
    @Inject
    DragonCaveRepository dragonCaveRepository;
    @Inject
    CoordinatesRepository coordinatesRepository;
    @Inject
    DragonHeadRepository dragonHeadRepository;

    public DragonService() {
    }

    @Transactional
    public DragonGetDTO createDragon(DragonCreateDTO d) {
        Person killer = null;
        DragonCave cave = null;
        Coordinates coordinates;
        DragonHead head;

        if(d.killer() != null && d.killer().id() != null) {
            killer = personRepository.findById(d.killer().id())
                    .orElse(null);
        }

        if (d.cave() != null && d.cave().id() == null && d.cave().depth() != null) {
            cave = dragonCaveRepository.save(new DragonCave(
                    null,
                    d.cave().depth(),
                    new ArrayList<>()
            ));
        } else if (d.cave() != null && d.cave().id() != null) {
            cave = dragonCaveRepository.findById(d.cave().id())
                    .orElse(null);
        }

        if(d.coordinates().id() == null){
            coordinates = coordinatesRepository.save(new Coordinates(
                    null,
                    d.coordinates().x(),
                    d.coordinates().y(),
                    new ArrayList<>()
            ));
        } else {
            coordinates = coordinatesRepository.findById(d.coordinates().id())
                    .orElse(null);
        }

        if(d.head().id() == null){
            head = dragonHeadRepository.save(new DragonHead(
                    null,
                    d.head().size(),
                    d.head().eyesCount(),
                    d.head().toothCount(),
                    new ArrayList<>()
            ));
        } else {
            head = dragonHeadRepository.findById(d.head().id())
                    .orElse(null);
        }

        Dragon dragon = new Dragon(
                d,
                coordinates,
                cave,
                killer,
                head
        );

        Dragon created = dragonRepository.save(dragon);
        return dragonToDto(created);
    }

    @Transactional
    public DragonGetDTO updateDragon(Long id, DragonGetDTO dragonDetails) {
        Dragon dragon = this.dragonRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Dragon not found with id: " + id));
        dragon.setName(dragonDetails.name());
        dragon.setAge(dragonDetails.age());
        dragon.setColor(dragonDetails.color());
        dragon.setType(dragonDetails.type());
        dragon.setCharacter(dragonDetails.character());

        if(dragonDetails.head() != null) {
            if(dragonDetails.head().id() != null) {
                DragonHead head = this.dragonHeadRepository.findById(dragonDetails.head().id())
                        .orElseThrow(() -> new ResourceNotFoundException("DragonHead not found with id: " + dragonDetails.head().id()));
                DragonHeadDto headDto = dragonDetails.head();
                if (headDto.eyesCount() != head.getEyesCount()) {
                    head.setEyesCount(headDto.eyesCount());
                }
                if (headDto.toothCount() != head.getToothCount()) {
                    head.setToothCount(headDto.toothCount());
                }
                if (headDto.size() != head.getSize()) {
                    head.setSize(headDto.size());
                }
                dragon.setHead(head);
            } else {
                DragonHead head = new DragonHead(
                        null,
                        dragonDetails.head().size(),
                        dragonDetails.head().eyesCount(),
                        dragonDetails.head().toothCount(),
                        new ArrayList<>()
                );
                dragon.setHead(dragonHeadRepository.save(head));
            }
        }
        if(dragonDetails.coordinates() != null) {
            if(dragonDetails.coordinates().id() != null) {
                Coordinates coordinates = this.coordinatesRepository.findById(dragonDetails.coordinates().id())
                        .orElseThrow(() -> new ResourceNotFoundException("Dragon Coordinates not found with id: " + dragonDetails.coordinates().id()));
                CoordinatesDto coordinatesDto = dragonDetails.coordinates();
                if (coordinates.getX() != coordinatesDto.x()) {
                    coordinates.setX(coordinatesDto.x());
                }
                if (coordinates.getY() != coordinatesDto.y()) {
                    coordinates.setY(coordinatesDto.y());
                }
                dragon.setCoordinates(coordinates);
            } else {
                Coordinates coordinates = new Coordinates(
                        null,
                        dragonDetails.coordinates().x(),
                        dragonDetails.coordinates().y(),
                        new ArrayList<>()
                );
                dragon.setCoordinates(coordinatesRepository.save(coordinates));
            }
        }

        if (dragonDetails.cave() != null) {
            if (dragonDetails.cave().id() != null) {
                DragonCave cave = this.dragonCaveRepository.findById(dragonDetails.cave().id())
                        .orElseThrow(() -> new ResourceNotFoundException("DragonCave not found with id: " + dragonDetails.cave().id()));
                DragonCaveDto caveDto = dragonDetails.cave();
                if (!caveDto.depth().equals(cave.getDepth())) {
                    cave.setDepth(caveDto.depth());
                }
                dragon.setCave(cave);
            } else {
                dragon.setCave(null);
            }
        }

        if (dragonDetails.killer() != null) {
            if (dragonDetails.killer().id() != null) {
                Person killer = this.personRepository.findById(dragonDetails.killer().id())
                        .orElseThrow(() -> new ResourceNotFoundException("Person not found with id: " + dragonDetails.killer().id()));
                dragon.setKiller(killer);
            } else {
                dragon.setKiller(null);
            }
        }

        dragonRepository.update(dragon);
        return dragonDetails;
    }

    @Transactional
    public void deleteDragon(Long id) {
        Optional<Dragon> optional = this.dragonRepository.findById(id);
        if(optional.isEmpty())
            return;
        Dragon dragon = optional.get();
        Set<Dragon> relatives = collectDragons(dragon);
        deleteDragons(relatives);
    }

    @Transactional
    public DragonGetDTO getDragonById(Long id) {
        Dragon dragon = dragonRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("No dragon with such id"));
        return dragonToDto(dragon);
    }

    @Transactional
    public List<DragonGetDTO> getAllDragons() {
        return this.dragonRepository.findAllPaginated().stream()
                .map(DragonService::dragonToDto)
                .toList();
    }

    @Transactional
    public void deleteDragonsByColor(Color color) {
        List<Dragon> dragons = dragonRepository.findByColor(color);
        Set<Dragon> relatives = new HashSet<>();
        for(Dragon dragon: dragons) {
            relatives.addAll(collectDragons(dragon));
        }
        deleteDragons(relatives);
    }

    @Transactional
    private void deleteDragons(
            Set<Dragon> relatives
    ) {
        List<Long> coordinatesIds = relatives.stream()
                .filter(d -> d.getCoordinates() != null)
                .map(d -> d.getCoordinates().getId())
                .toList();
        List<Long> personIds = relatives.stream()
                .filter(d -> d.getKiller() != null)
                .map(d -> d.getKiller().getId())
                .toList();
        List<Long> headIds = relatives.stream()
                .filter(d -> d.getHead() != null)
                .map(d -> d.getHead().getId())
                .toList();
        List<Long> caveIds = relatives.stream()
                .filter(d -> d.getCave() != null)
                .map(d -> d.getCave().getId())
                .toList();
        dragonRepository.deleteByIds(
                relatives.stream()
                        .map(Dragon::getId)
                        .toList()
        );
        coordinatesRepository.deleteByIds(coordinatesIds);
        personRepository.deleteByIds(personIds);
        dragonHeadRepository.deleteByIds(headIds);
        dragonCaveRepository.deleteByIds(caveIds);
    }

    private Set<Dragon> collectDragons(Dragon start) {
        Set<Dragon> visited = new HashSet<>();
        Deque<Dragon> stack = new ArrayDeque<>();
        stack.push(start);

        while (!stack.isEmpty()) {
            Dragon current = stack.pop();
            if (!visited.add(current)) continue;


            if (current.getCoordinates() != null)
                stack.addAll(
                        dragonRepository.findAllByCoordinatesId(
                                current.getCoordinates().getId()
                ));
            if (current.getHead() != null) {
                stack.addAll(
                        dragonRepository.findAllByHeadId(
                                current.getHead().getId()
                        )
                );
            }
            if (current.getCave() != null)
                stack.addAll(
                        dragonRepository.findAllByCaveId(
                                current.getCave().getId()
                        )
                );
            if (current.getKiller() != null)
                stack.addAll(
                        dragonRepository.findAllByKillerId(
                                current.getKiller().getId()
                        )
                );
        }
        return visited;
    }

    @Transactional
    private static DragonGetDTO dragonToDto(Dragon d) {
        Person killer = d.getKiller();
        Location loc = killer != null ? killer.getLocation() : null;
        LocationDto locDto = loc == null ? null : new LocationDto(
                loc.getId(),
                loc.getX(),
                loc.getY(),
                loc.getZ()
        );
        PersonDto killerDto = killer == null ? null : new PersonDto(
                killer.getId(),
                killer.getName(),
                killer.getEyeColor(),
                killer.getHairColor(),
                locDto,
                killer.getBirthday(),
                killer.getHeight(),
                killer.getNationality()
        );

        DragonCave cave = d.getCave();
        DragonCaveDto caveDto = null;
        if (cave != null) {
            caveDto = new DragonCaveDto(
                    cave.getId(),
                    cave.getDepth()
            );
        }

        return new DragonGetDTO(
                d.getId(),
                d.getName(),
                new CoordinatesDto(
                        d.getCoordinates().getId(),
                        d.getCoordinates().getX(),
                        d.getCoordinates().getY()
                ),
                d.getCreationDate(),
                caveDto,
                killerDto,
                d.getAge(),
                d.getColor(),
                d.getType(),
                d.getCharacter(),
                new DragonHeadDto(
                        d.getHead().getId(),
                        d.getHead().getSize(),
                        d.getHead().getEyesCount(),
                        d.getHead().getToothCount()
                )
        );
    }
}
