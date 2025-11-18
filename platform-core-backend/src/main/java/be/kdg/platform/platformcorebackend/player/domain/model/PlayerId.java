package be.kdg.platform.platformcorebackend.player.domain.model;

import java.util.UUID;

public record PlayerId(UUID value) {
    public static PlayerId newId() {
        return new PlayerId(UUID.randomUUID());
    }
}