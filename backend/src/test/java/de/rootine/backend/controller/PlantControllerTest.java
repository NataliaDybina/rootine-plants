package de.rootine.backend.controller;

import de.rootine.backend.model.Plant;
import de.rootine.backend.repository.PlantRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.List;

import static de.rootine.backend.PlantTestData.plant;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class PlantControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PlantRepo repo;

    @BeforeEach
    void cleanUp() {
        repo.deleteAll();
    }

    // A complete, valid plant as JSON. Tests only change the name, e.g. "" for a validation error.
    private static String plantJson(String name) {
        return """
                {
                    "name": "%s",
                    "species": "Monstera deliciosa",
                    "location": "INDOOR",
                    "room": "Kitchen",
                    "windowDirection": "EAST",
                    "windowDistance": "AT_WINDOW",
                    "notes": "Likes bright light",
                    "lastWateredAt": "2026-12-09T10:00:00Z"
                }
                """.formatted(name);
    }

    @Test
    void getAllPlants_returnsOnlyOwnPlants() throws Exception {
        repo.save(plant("1", "user1", "Kitchen Monstera"));
        repo.save(plant("2", "user2", "Plant"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/plants")
                        .with(oauth2Login().attributes(a -> a.put("sub", "user1"))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].name").value("Kitchen Monstera"))
                .andExpect(jsonPath("$[0].location").value("INDOOR"))
                .andExpect(jsonPath("$[0].userId").doesNotExist());
    }

    @Test
    void getAllPlants_withoutPlants_returnsEmptyList() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/plants")
                        .with(oauth2Login().attributes(a -> a.put("sub", "user1"))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getAllPlants_withoutLogin_returns401() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/plants"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @Test
    void createPlant_returnsCreatedPlant() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/plants")
                        .with(oauth2Login().attributes(a -> a.put("sub", "user1")))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(plantJson("Kitchen Monstera"))
                )
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty());

        List<Plant> savedPlants = repo.findAll();
        assertEquals(1, savedPlants.size());
        assertEquals("user1", savedPlants.getFirst().userId());
        assertEquals("Kitchen Monstera", savedPlants.getFirst().name());
    }

    @Test
    void createPlant_withEmptyName_returns400() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/plants")
                        .with(oauth2Login().attributes(a -> a.put("sub", "user1")))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(plantJson(""))
                )
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void createPlant_withoutLogin_returns401() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/plants")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(plantJson("Kitchen Monstera"))
                )
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @Test
    void createPlant_withoutLocation_returns400() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/plants")
                        .with(oauth2Login().attributes(a -> a.put("sub", "user1")))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name" : "Kitchen Monstera",
                                    "species" : "Monstera deliciosa",
                                    "room": "Kitchen",
                                    "windowDirection": "EAST",
                                    "windowDistance": "AT_WINDOW",
                                    "notes": "Likes bright light",
                                    "lastWateredAt": "2026-12-09T10:00:00Z"
                                }
                                """)
                )
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(jsonPath("$.errors.location").exists());
    }

    @Test
    void createPlant_outdoorWithoutWindowDistance_returns201() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/plants")
                        .with(oauth2Login().attributes(a -> a.put("sub", "user1")))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name" : "Balcony rosemary",
                                    "location" : "OUTDOOR",
                                    "windowDirection": "SOUTH"
                                }
                                """)
                )
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(jsonPath("$.windowDistance").doesNotExist());
    }

    @Test
    void getPlantById_returnsPlant() throws Exception {
        repo.save(plant("1", "user1", "Kitchen Monstera"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/plants/1")
                        .with(oauth2Login().attributes(a -> a.put("sub", "user1"))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(jsonPath("$.name").value("Kitchen Monstera"));
    }

    @Test
    void getPlantById_unknownId_returns404() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/plants/1")
                        .with(oauth2Login().attributes(a -> a.put("sub", "user1"))))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void getPlantById_ofAnotherUser_returns404() throws Exception {
        repo.save(plant("1", "user1", "Kitchen Monstera"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/plants/1")
                        .with(oauth2Login().attributes(a -> a.put("sub", "user2"))))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void updatePlant_returnsUpdatedPlant() throws Exception {
        repo.save(plant("1", "user1", "Kitchen Monstera"));

        mockMvc.perform(MockMvcRequestBuilders.put("/api/plants/1")
                        .with(oauth2Login().attributes(a -> a.put("sub", "user1")))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(plantJson("Kitchen Monstera2"))
                )
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(jsonPath("$.id").isNotEmpty());

        List<Plant> savedPlants = repo.findAll();
        assertEquals(1, savedPlants.size());
        assertEquals("user1", savedPlants.getFirst().userId());
        assertEquals("Kitchen Monstera2", savedPlants.getFirst().name());
    }

    @Test
    void updatePlant_ofAnotherUser_returns404() throws Exception {
        repo.save(plant("1", "user1", "Kitchen Monstera"));

        mockMvc.perform(MockMvcRequestBuilders.put("/api/plants/1")
                        .with(oauth2Login().attributes(a -> a.put("sub", "user2")))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(plantJson("Kitchen Monstera2"))
                )
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void updatePlant_withEmptyName_returns400() throws Exception {
        repo.save(plant("1", "user1", "Kitchen Monstera"));

        mockMvc.perform(MockMvcRequestBuilders.put("/api/plants/1")
                        .with(oauth2Login().attributes(a -> a.put("sub", "user1")))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(plantJson(""))
                )
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());

        assertEquals("Kitchen Monstera", repo.findAll().getFirst().name());
    }

    @Test
    void deletePlant_returns204AndRemovesPlant() throws Exception {
        repo.save(plant("1", "user1", "Kitchen Monstera"));

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/plants/1")
                        .with(oauth2Login().attributes(a -> a.put("sub", "user1")))
                        .with(csrf())
                )
                .andExpect(MockMvcResultMatchers.status().isNoContent());

        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void deletePlant_ofAnotherUser_returns404AndKeepsPlant() throws Exception {
        repo.save(plant("1", "user1", "Kitchen Monstera"));

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/plants/1")
                        .with(oauth2Login().attributes(a -> a.put("sub", "user2")))
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isNotFound());

        assertEquals(1, repo.findAll().size());
    }
}
