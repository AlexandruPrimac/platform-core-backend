package be.kdg.platform.platformcorebackend.gameRegistry.adapter.in;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.GameStatus;

public record UpdateGameStatusRequestDto(
        GameStatus status
) {}