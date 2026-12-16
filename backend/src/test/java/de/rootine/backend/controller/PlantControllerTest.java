package de.rootine.backend.controller;

import de.rootine.backend.repository.PlantRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static de.rootine.backend.PlantTestData.plant;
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

}
