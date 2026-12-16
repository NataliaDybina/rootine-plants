package de.rootine.backend;

import de.rootine.backend.model.Location;
import de.rootine.backend.model.Plant;
import de.rootine.backend.model.WindowDirection;
import de.rootine.backend.model.WindowDistance;

import java.time.Instant;

public class PlantTestData {

    private PlantTestData() {
    }

    public static Plant plant(String id, String userId, String name) {
        return Plant.builder()
                .id(id)
                .userId(userId)
                .name(name)
                .species("Monstera deliciosa")
                .location(Location.INDOOR)
                .room("Kitchen")
                .windowDirection(WindowDirection.EAST)
                .windowDistance(WindowDistance.AT_WINDOW)
                .notes("Likes bright light")
                .wateringIntervalDays(7)
                .lastWateredAt(Instant.parse("2026-12-09T10:00:00Z"))
                .nextWateringAt(Instant.parse("2026-12-16T10:00:00Z"))
                .createdAt(Instant.parse("2026-12-01T10:00:00Z"))
                .build();
    }
}
