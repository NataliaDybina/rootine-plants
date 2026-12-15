package de.rootine.backend.controller;

import de.rootine.backend.dto.CurrentUserResponse;
import de.rootine.backend.model.AppUser;
import de.rootine.backend.service.AppUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserService appUserService;

    @GetMapping("/me")
    public CurrentUserResponse getMe(@AuthenticationPrincipal OAuth2User oAuth2User) {
        AppUser user = appUserService.getById(oAuth2User.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return new CurrentUserResponse(user.username(), user.avatarUrl());
    }
}
