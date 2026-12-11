package de.rootine.backend.service;

import de.rootine.backend.model.AppUser;
import de.rootine.backend.repository.AppUserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AppUserService {

    private final AppUserRepo appUserRepo;
    private final Clock clock;

    public Optional<AppUser> getById(String id) {
        return appUserRepo.findById(id);
    }

    public void updateOrCreate(OAuth2User oAuth2User) {
        appUserRepo.findById(oAuth2User.getName())
                .ifPresentOrElse(
                        appUser -> updateAppUser(appUser, oAuth2User),
                        () -> createAppUser(oAuth2User));
    }

    private void createAppUser(OAuth2User oAuth2User) {
        AppUser newUser = AppUser.builder()
                .id(oAuth2User.getName()) // user id from GitHub
                .username(oAuth2User.getAttribute("login"))
                .avatarUrl(oAuth2User.getAttribute("avatar_url"))
                .createdAt(Instant.now(clock))
                .build();
        appUserRepo.save(newUser);
    }

    private void updateAppUser(AppUser appUser, OAuth2User oAuth2User) {
        AppUser updatedUser = appUser.toBuilder()
                .username(oAuth2User.getAttribute("login"))
                .avatarUrl(oAuth2User.getAttribute("avatar_url"))
                .build();
        appUserRepo.save(updatedUser);
    }
}
