package de.rootine.backend.service;

import de.rootine.backend.dto.PlantRequest;
import de.rootine.backend.dto.PlantResponse;
import de.rootine.backend.model.Plant;
import de.rootine.backend.repository.PlantRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlantService {

    private final PlantRepo plantRepo;
    private final Clock clock;
    private final IdService idService;


    private static PlantResponse toPlantResponse(Plant plant) {
        return PlantResponse.builder()
                .id(plant.id())
                .name(plant.name())
                .species(plant.species())
                .location(plant.location())
                .room(plant.room())
                .windowDirection(plant.windowDirection())
                .windowDistance(plant.windowDistance())
                .notes(plant.notes())
                .wateringIntervalDays(plant.wateringIntervalDays())
                .lastWateredAt(plant.lastWateredAt())
                .nextWateringAt(plant.nextWateringAt())
                .createdAt(plant.createdAt())
                .build();
    }

    public List<PlantResponse> findAllByUserId(String userId) {
        return plantRepo.findAllByUserId(userId).stream().map(PlantService::toPlantResponse).toList();
    }

    public PlantResponse createPlant(String userId, PlantRequest plantRequest) {
        Plant plant = Plant.builder()
                .id(idService.randomUUID())
                .userId(userId)
                .name(plantRequest.name())
                .species(plantRequest.species())
                .location(plantRequest.location())
                .room(plantRequest.room())
                .windowDirection(plantRequest.windowDirection())
                .windowDistance(plantRequest.windowDistance())
                .notes(plantRequest.notes())
                .lastWateredAt(plantRequest.lastWateredAt())
                .createdAt(Instant.now(clock))
                .build();
        return toPlantResponse(plantRepo.save(plant));
    }
}
