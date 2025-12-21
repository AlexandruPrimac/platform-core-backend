package be.kdg.platform.platformcorebackend.player.adapter.in.request.lobby;

import be.kdg.platform.platformcorebackend.player.domain.enums.LobbyMode;

/**
 * Request DTO for choose mode operations.
 */
public record ChooseModeRequest(
        LobbyMode mode
) {
}