package be.kdg.platform.platformcorebackend.player.domain.valueObjects;


import java.util.List;

public record PlayerGamesView(
        List<PlayerGameView> games
) {}