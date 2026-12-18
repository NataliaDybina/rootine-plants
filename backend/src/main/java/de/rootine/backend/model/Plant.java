package de.rootine.backend.model;

import lombok.Builder;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Builder(toBuilder = true)
@Document(collection = "plants")
public record Plant(String id,
                    String userId,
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
                    Instant createdAt) {
}
