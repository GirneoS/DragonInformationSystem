package org.example.dragoninformationsystem.util;

import org.example.dragoninformationsystem.model.dto.*;
import org.example.dragoninformationsystem.model.entity.*;

public class Util {
    public static OperationDto operationToDto(Operation operation) {
        return new OperationDto(
                operation.getId(),
                operation.getStatus(),
                operation.getUser().getName(),
                operation.getNumberOfUploadedEntities()
        );
    }

    public static DragonGetDTO dragonToDto(Dragon d) {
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
                killer.getHairColor() == null ? "" : killer.getHairColor().toString(),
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
                d.getColor() == null ? "" : d.getColor().toString(),
                d.getType() == null ? "" : d.getType().toString(),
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
