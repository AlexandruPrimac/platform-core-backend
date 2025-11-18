package be.kdg.platform.platformcorebackend.player.adapater.in.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreatePlayerRequest(
        @NotBlank String username,
        @Email String email
) { }