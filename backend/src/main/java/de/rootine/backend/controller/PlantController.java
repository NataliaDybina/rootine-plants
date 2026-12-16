package de.rootine.backend.controller;

import de.rootine.backend.dto.PlantResponse;
import de.rootine.backend.service.PlantService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
