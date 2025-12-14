package org.example.dragoninformationsystem.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.dragoninformationsystem.model.entity.Location;
import org.example.dragoninformationsystem.repository.LocationRepository;

import java.util.List;

@ApplicationScoped
public class LocationService {
    @Inject
    private LocationRepository locationRepository;
    public Location create(Location location) {
        return locationRepository.save(location);
    }
    public List<Location> getAll() {
        return locationRepository.findAll();
    }

}
