package de.rootine.backend.dto;

import de.rootine.backend.model.Location;
import de.rootine.backend.model.WindowDirection;
import de.rootine.backend.model.WindowDistance;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.Instant;

@Builder(toBuilder = true)
public record PlantRequest(
        @NotBlank
        String name,
        String species,
        @NotNull
        Location location,
        String room,
        @NotNull
        WindowDirection windowDirection,
        // optional: not used for outdoor plants
        WindowDistance windowDistance,
        String notes,
        Instant lastWateredAt
) {
}
