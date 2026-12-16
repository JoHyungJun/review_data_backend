package dev.reviewdata.backend.user.api.dto;

import java.time.Instant;
import java.util.UUID;

public record UserRegistrationResponse(UUID id, String email, Instant createdAt) {
}
