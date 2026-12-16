package de.rootine.backend.service;

import de.rootine.backend.dto.PlantResponse;
import de.rootine.backend.model.Plant;
import de.rootine.backend.repository.PlantRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlantService {

    private final PlantRepo plantRepo;

    public PlantService(PlantRepo plantRepo) {
        this.plantRepo = plantRepo;
    }

    static PlantResponse toPlantResponse(Plant plant) {
        return new PlantResponse(plant.id(), plant.name(), plant.species(), plant.location(), plant.room(),
                plant.windowDirection(), plant.windowDistance(), plant.notes(),
                plant.wateringIntervalDays(), plant.lastWateredAt(), plant.nextWateringAt(), plant.createdAt());
    }

    public List<PlantResponse> findAllByUserId(String userId) {
        return plantRepo.findAllByUserId(userId).stream().map(PlantService::toPlantResponse).toList();
    }
}
