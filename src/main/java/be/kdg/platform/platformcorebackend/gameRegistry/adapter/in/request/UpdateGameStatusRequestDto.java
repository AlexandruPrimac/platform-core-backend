package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in.request;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.GameStatus;

/**
 * DTO for the status update request body.
 *
 * @param status the new {@link GameStatus} to apply
 */

public record UpdateGameStatusRequestDto(
        GameStatus status
) {}