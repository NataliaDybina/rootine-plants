package de.rootine.backend.exception;

public class PlantNotFoundException extends RuntimeException {
    public PlantNotFoundException(String id) {
        super("Plant with id: " + id + " not found");
    }
}
