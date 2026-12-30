package de.rootine.backend.service;

import de.rootine.backend.dto.PlantRequest;
import de.rootine.backend.dto.PlantResponse;
import de.rootine.backend.exception.PlantNotFoundException;
import de.rootine.backend.model.Location;
import de.rootine.backend.model.Plant;
import de.rootine.backend.model.WindowDirection;
import de.rootine.backend.model.WindowDistance;
import de.rootine.backend.repository.PlantRepo;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static de.rootine.backend.PlantTestData.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class PlantServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");
    private final PlantRepo repo = mock(PlantRepo.class);
    private final Clock clock = Clock.fixed(NOW, ZoneId.systemDefault());
    private final IdService idService = mock(IdService.class);
    private final PlantService service = new PlantService(repo, clock, idService);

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

    @Test
    void createPlant_returnsPlant() {
        PlantRequest plantRequest = plantRequest("Asterix");
        String fixedId = "1";
        PlantResponse expectedResponse = plantResponse(fixedId, "Asterix");
        when(idService.randomUUID()).thenReturn(fixedId);
        when(repo.save(any(Plant.class))).thenAnswer(i -> i.getArgument(0));

        PlantResponse actualResponse = service.createPlant("user1", plantRequest);

        assertEquals(expectedResponse, actualResponse);
        verify(repo).save(any(Plant.class));
        verify(idService).randomUUID();
    }

    @Test
    void createPlant_withoutLastWatered_keepsItNull() {
        PlantRequest plantRequest = PlantRequest.builder()
                .name("testName")
                .species("Monstera deliciosa")
                .location(Location.INDOOR)
                .room("Kitchen")
                .windowDirection(WindowDirection.EAST)
                .windowDistance(WindowDistance.AT_WINDOW)
                .notes("Likes bright light")
                .build();
        String fixedId = "1";
        PlantResponse expectedResponse = PlantResponse.builder()
                .id(fixedId)
                .name("testName")
                .species("Monstera deliciosa")
                .location(Location.INDOOR)
                .room("Kitchen")
                .windowDirection(WindowDirection.EAST)
                .windowDistance(WindowDistance.AT_WINDOW)
                .notes("Likes bright light")
                .createdAt(Instant.parse("2026-12-01T10:00:00Z"))
                .build();

        when(idService.randomUUID()).thenReturn(fixedId);
        when(repo.save(any(Plant.class))).thenAnswer(i -> i.getArgument(0));

        PlantResponse actualResponse = service.createPlant("user1", plantRequest);

        assertEquals(expectedResponse, actualResponse);
        verify(repo).save(any(Plant.class));
        verify(idService).randomUUID();
    }

    @Test
    void findByIdAndUserId_returnsPlantAsResponse() {
        Plant plant = plant("1", "user1", "Kitchen Monstera");
        when(repo.findByIdAndUserId("1", "user1")).thenReturn(Optional.of(plant));

        PlantResponse actualPlant = service.findByIdAndUserId("1", "user1");

        PlantResponse expectedPlant = new PlantResponse("1", "Kitchen Monstera", "Monstera deliciosa",
                Location.INDOOR, "Kitchen", WindowDirection.EAST, WindowDistance.AT_WINDOW, "Likes bright light", 7,
                plant.lastWateredAt(), plant.nextWateringAt(), plant.createdAt());
        assertEquals(expectedPlant, actualPlant);
    }

    @Test
    void findByIdAndUserId_unknownId_throwsPlantNotFound() {
        when(repo.findByIdAndUserId("1", "user1")).thenReturn(Optional.empty());

        assertThrows(PlantNotFoundException.class, () -> service.findByIdAndUserId("1", "user1"));
    }

    @Test
    void updatePlant_changesEditableFieldsAndKeepsTheRest() {
        Plant storedPlant = plant("1", "user1", "Kitchen Monstera");
        when(repo.findByIdAndUserId("1", "user1")).thenReturn(Optional.of(storedPlant));
        when(repo.save(any(Plant.class))).thenAnswer(i -> i.getArgument(0));
        PlantRequest request = plantRequest("Living room Monstera").toBuilder()
                .room("Living room")
                .windowDistance(WindowDistance.ONE_TO_TWO_M)
                .lastWateredAt(null)
                .build();

        PlantResponse actual = service.updatePlant("1", "user1", request);

        PlantResponse expected = new PlantResponse("1", "Living room Monstera", "Monstera deliciosa",
                Location.INDOOR, "Living room", WindowDirection.EAST, WindowDistance.ONE_TO_TWO_M,
                "Likes bright light", 7,
                Instant.parse("2026-12-09T10:00:00Z"),
                Instant.parse("2026-12-16T10:00:00Z"),
                Instant.parse("2026-12-01T10:00:00Z"));
        assertEquals(expected, actual);
        verify(repo).save(argThat(saved -> "user1".equals(saved.userId())));
    }

    @Test
    void updatePlant_unknownId_throwsPlantNotFound() {
        when(repo.findByIdAndUserId("1", "user1")).thenReturn(Optional.empty());
        PlantRequest request = plantRequest("Kitchen Monstera");

        assertThrows(PlantNotFoundException.class, () -> service.updatePlant("1", "user1", request));
        verify(repo, never()).save(any(Plant.class));
    }

    @Test
    void deletePlant_removesPlant() {
        Plant storedPlant = plant("1", "user1", "Kitchen Monstera");
        when(repo.findByIdAndUserId("1", "user1")).thenReturn(Optional.of(storedPlant));

        service.deletePlant("1", "user1");

        verify(repo, times(1)).deleteById("1");
    }

    @Test
    void deletePlant_unknownId_throwsPlantNotFound() {
        when(repo.findByIdAndUserId("1", "user1")).thenReturn(Optional.empty());
        assertThrows(PlantNotFoundException.class, () -> service.deletePlant("1", "user1"));
        verify(repo, never()).deleteById("1");
    }
}
