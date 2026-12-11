package de.rootine.backend.model;

import lombok.Builder;

import java.time.Instant;

@Builder(toBuilder = true)
public record AppUser(
        String id,
        String username,
        String avatarUrl,
        Instant createdAt
) {
}
