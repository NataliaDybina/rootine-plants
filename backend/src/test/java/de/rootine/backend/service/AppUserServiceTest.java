package de.rootine.backend.service;

import de.rootine.backend.model.AppUser;
import de.rootine.backend.repository.AppUserRepo;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AppUserServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-11T10:00:00Z");

    private final AppUserRepo repo = mock(AppUserRepo.class);
    private final Clock clock = Clock.fixed(NOW, ZoneId.systemDefault());
    private final AppUserService service = new AppUserService(repo, clock);

    private final OAuth2User oAuth2User = new DefaultOAuth2User(List.of(),
            Map.of("id", "123", "login", "testUser", "avatar_url", "testUrl"), "id");

    @Test
    void getById_returnsAppUser() {
        AppUser expectedUser = new AppUser("123", "testUser", "testUrl", NOW);
        when(repo.findById("123")).thenReturn(Optional.of(expectedUser));

        AppUser actualUser = service.getById("123").orElse(null);

        assertEquals(expectedUser, actualUser);
    }

    @Test
    void updateOrCreate_newUser_savesUserWithCreatedAt() {
        when(repo.findById("123")).thenReturn(Optional.empty());
        AppUser expectedUser = new AppUser("123", "testUser", "testUrl", NOW);

        service.updateOrCreate(oAuth2User);

        verify(repo).save(expectedUser);
    }

    @Test
    void updateOrCreate_existingUser_updatesNameAndAvatarKeepsCreatedAt() {
        Instant createdBefore = NOW.minusSeconds(1);
        AppUser existingUser = new AppUser("123", "oldName", "oldUrl", createdBefore);
        when(repo.findById("123")).thenReturn(Optional.of(existingUser));

        service.updateOrCreate(oAuth2User);

        verify(repo).save(new AppUser("123", "testUser", "testUrl", createdBefore));
    }
}
