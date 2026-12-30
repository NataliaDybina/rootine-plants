package de.rootine.backend.controller;

import de.rootine.backend.dto.PlantRequest;
import de.rootine.backend.dto.PlantResponse;
import de.rootine.backend.service.PlantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plants")
public class PlantController {

    private final PlantService plantService;

    public PlantController(PlantService plantService) {
        this.plantService = plantService;
    }

    @GetMapping
    public List<PlantResponse> getAllPlants(@AuthenticationPrincipal OAuth2User user) {
        return plantService.findAllByUserId(user.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlantResponse createPlant(@AuthenticationPrincipal OAuth2User user, @Valid @RequestBody PlantRequest plantRequest) {
        return plantService.createPlant(user.getName(), plantRequest);
    }

    @GetMapping("/{id}")
    public PlantResponse getPlantById(@AuthenticationPrincipal OAuth2User user, @PathVariable String id) {
        return plantService.findByIdAndUserId(id, user.getName());
    }

    @PutMapping("/{id}")
    public PlantResponse updatePlant(@AuthenticationPrincipal OAuth2User user,
                                     @PathVariable String id,
                                     @Valid @RequestBody PlantRequest plantRequest) {
        return plantService.updatePlant(id, user.getName(), plantRequest);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePlant(@AuthenticationPrincipal OAuth2User user, @PathVariable String id) {
        plantService.deletePlant(id, user.getName());
    }
}
