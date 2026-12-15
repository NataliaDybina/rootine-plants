package de.rootine.backend.controller;

import de.rootine.backend.model.AppUser;
import de.rootine.backend.repository.AppUserRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.time.Instant;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;


@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private AppUserRepo appUserRepo;

    @BeforeEach
    void cleanUp() {
        appUserRepo.deleteAll();
    }

    @Test
    void getMe_withSavedUser_returnsUser() throws Exception {
        appUserRepo.save(new AppUser("123", "testUser", "testAvatarUrl",
                Instant.parse("2026-12-11T10:00:00Z")));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/auth/me")
                        .with(oauth2Login().attributes(a -> a.put("sub", "123"))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json("""
                        {
                        "username":"testUser",
                        "avatarUrl":"testAvatarUrl"
                        }
                        """));
    }

    @Test
    void getMe_noSavedUser_returnsUnauthorized() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/auth/me")
                        .with(oauth2Login().attributes(a -> a.put("sub", "123"))))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @Test
    void getMe_noLogin_returnsUnauthorized() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/auth/me"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @Test
    void logout_withCsrfToken_returnsOk() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/logout")
                        .with(oauth2Login())
                        .with(csrf())
                )
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    void logout_withoutCsrfToken_returnsForbidden() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/logout")
                        .with(oauth2Login())
                )
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }
}
