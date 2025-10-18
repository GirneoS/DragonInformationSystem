package org.example.dragoninformationsystem.config;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import org.example.dragoninformationsystem.controller.DragonCaveController;
import org.example.dragoninformationsystem.controller.DragonController;
import org.example.dragoninformationsystem.controller.PersonController;
import org.example.dragoninformationsystem.exception.GlobalExceptionHandler;

import java.util.HashSet;
import java.util.Set;

@ApplicationPath("/api")
public class ApplicationConfig extends Application {
    
    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();
        
        // Register controllers
        classes.add(DragonController.class);
        classes.add(PersonController.class);
        classes.add(DragonCaveController.class);
        
        // Register exception handlers
        classes.add(GlobalExceptionHandler.class);
        
        return classes;
    }
}
