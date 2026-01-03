package org.example.dragoninformationsystem.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.example.dragoninformationsystem.model.dto.*;
import org.example.dragoninformationsystem.exception.ResourceNotFoundException;
import org.example.dragoninformationsystem.model.entity.*;
import org.example.dragoninformationsystem.model.enums.Color;
import org.example.dragoninformationsystem.model.enums.DragonType;
import org.example.dragoninformationsystem.model.enums.OperationStatus;
import org.example.dragoninformationsystem.repository.*;
import org.example.dragoninformationsystem.util.Util;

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
    @Inject
    HistoryRepository historyRepository;
    @Inject
    UserService userService;
    @Inject
    UserRepository userRepository;
    @Inject
    HistoryService historyService;

    public DragonService() {
    }

    @Transactional
    public void uploadDragons(@Valid UploadRequest uploadRequest) {
        String username = uploadRequest.username();
        DragonCreateDTO[] dragonsToUpload = uploadRequest.dragons();

        User user = userRepository.findByName(username)
                .orElseGet(() -> userService.createUser(username));

        for (DragonCreateDTO dto : dragonsToUpload) {
            Dragon dragon = parseDragonCreateDto(dto);
            dragonRepository.save(dragon);
        }
        Operation operation = new Operation(
                null,
                OperationStatus.APPROVED,
                user,
                dragonsToUpload.length
        );
        historyRepository.save(operation);
    }

    @Transactional
    public DragonGetDTO createDragon(@Valid DragonCreateDTO dto) {
        Dragon dragon = parseDragonCreateDto(dto);

        Dragon created = dragonRepository.save(dragon);
        return Util.dragonToDto(created);
    }

    @Transactional
    public DragonGetDTO updateDragon(Long id, @Valid DragonGetDTO dragonDetails) {
        Dragon dragon = this.dragonRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Dragon not found with id: " + id));
        dragon.setName(dragonDetails.name());
        dragon.setAge(dragonDetails.age());
        dragon.setColor(
                dragonDetails.color() == null || dragonDetails.color().isEmpty()
                        ? null
                        : Color.valueOf(dragonDetails.color())
        );
        dragon.setType(
                dragonDetails.type() == null || dragonDetails.type().isEmpty()
                        ? null
                        : DragonType.valueOf(dragonDetails.type()));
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
            DragonCave cave;
            if (dragonDetails.cave().id() != null) {
                cave = this.dragonCaveRepository.findById(dragonDetails.cave().id())
                        .orElseThrow(() -> new ResourceNotFoundException("DragonCave not found with id: " + dragonDetails.cave().id()));
                DragonCaveDto caveDto = dragonDetails.cave();
                if (!caveDto.depth().equals(cave.getDepth())) {
                    cave.setDepth(caveDto.depth());
                }
            } else {
                cave = null;
                if (dragonDetails.cave().depth() != null)
                    cave = dragonCaveRepository.save(new DragonCave(
                            null,
                            dragonDetails.cave().depth(),
                            List.of())
                    );
            }
            dragon.setCave(cave);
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
        return Util.dragonToDto(dragon);
    }

    @Transactional
    public List<DragonGetDTO> getAllDragons() {
        return this.dragonRepository.findAllPaginated().stream()
                .map(Util::dragonToDto)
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

    private Dragon parseDragonCreateDto(DragonCreateDTO dto) {
        Person killer = null;
        DragonCave cave = null;
        Coordinates coordinates;
        DragonHead head;

        if(dto.killer() != null && dto.killer().id() != null) {
            killer = personRepository.findById(dto.killer().id())
                    .orElse(null);
        }

        if (dto.cave() != null && dto.cave().id() == null && dto.cave().depth() != null) {
            cave = dragonCaveRepository.save(new DragonCave(
                    null,
                    dto.cave().depth(),
                    new ArrayList<>()
            ));
        } else if (dto.cave() != null && dto.cave().id() != null) {
            cave = dragonCaveRepository.findById(dto.cave().id())
                    .orElse(null);
        }

        if(dto.coordinates().id() == null){
            coordinates = coordinatesRepository.save(new Coordinates(
                    null,
                    dto.coordinates().x(),
                    dto.coordinates().y(),
                    new ArrayList<>()
            ));
        } else {
            coordinates = coordinatesRepository.findById(dto.coordinates().id())
                    .orElse(null);
        }

        if(dto.head().id() == null){
            head = dragonHeadRepository.save(new DragonHead(
                    null,
                    dto.head().size(),
                    dto.head().eyesCount(),
                    dto.head().toothCount(),
                    new ArrayList<>()
            ));
        } else {
            head = dragonHeadRepository.findById(dto.head().id())
                    .orElse(null);
        }

        return new Dragon(
                dto,
                coordinates,
                cave,
                killer,
                head
        );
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
}
