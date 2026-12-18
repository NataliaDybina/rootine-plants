package de.rootine.backend.dto;

import de.rootine.backend.model.Location;
import de.rootine.backend.model.WindowDirection;
import de.rootine.backend.model.WindowDistance;
import lombok.Builder;

import java.time.Instant;

@Builder(toBuilder = true)
public record PlantResponse(String id,
                            String name,
                            String species,
                            Location location,
                            String room,
                            WindowDirection windowDirection,
                            WindowDistance windowDistance,
                            String notes,
                            Integer wateringIntervalDays,
                            Instant lastWateredAt,
                            Instant nextWateringAt,
                            Instant createdAt
) {
}
