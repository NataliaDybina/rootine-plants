package de.rootine.backend.service;

import de.rootine.backend.dto.PlantResponse;
import de.rootine.backend.model.Location;
import de.rootine.backend.model.Plant;
import de.rootine.backend.model.WindowDirection;
import de.rootine.backend.model.WindowDistance;
import de.rootine.backend.repository.PlantRepo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static de.rootine.backend.PlantTestData.plant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlantServiceTest {

    private final PlantRepo repo = mock(PlantRepo.class);
    private final PlantService service = new PlantService(repo);

    @Test
    void findAllByUserId_returnsPlantsAsResponses() {
        Plant plant = plant("1", "user1", "Kitchen Monstera");
        when(repo.findAllByUserId("user1")).thenReturn(List.of(plant));

        List<PlantResponse> actualList = service.findAllByUserId("user1");

        List<PlantResponse> expectedList = List.of(new PlantResponse("1", "Kitchen Monstera", "Monstera deliciosa",
                Location.INDOOR, "Kitchen", WindowDirection.EAST, WindowDistance.AT_WINDOW, "Likes bright light", 7,
                plant.lastWateredAt(), plant.nextWateringAt(), plant.createdAt()));
        assertEquals(expectedList, actualList);
    }
}
