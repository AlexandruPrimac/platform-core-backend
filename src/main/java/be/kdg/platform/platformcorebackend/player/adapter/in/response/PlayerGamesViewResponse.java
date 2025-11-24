package be.kdg.platform.platformcorebackend.player.adapter.in.response;

import java.util.List;

public record PlayerGamesViewResponse(
        List<PlayerGameViewResponse> games
) { }
