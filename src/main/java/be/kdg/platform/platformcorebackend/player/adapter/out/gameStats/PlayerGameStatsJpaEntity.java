package be.kdg.platform.platformcorebackend.player.adapter.out.gameStats;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "player_game_stats",
        schema = "platform_core_player",
        uniqueConstraints = @UniqueConstraint(columnNames = {"player_id", "game_id"})
)
/**
 * JPA entity for player game stats.
 */
public class PlayerGameStatsJpaEntity {

    private static final String CLASS_NAME = PlayerGameStatsJpaEntity.class.getSimpleName();

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Column(name = "game_id", nullable = false)
    private UUID gameId;

    @Column(name = "games_played", nullable = false)
    private int gamesPlayed;

    @Column(name = "total_playtime_seconds", nullable = false)
    private long totalPlaytimeSeconds;

    @Column(name = "wins", nullable = false)
    private int wins;

    @Column(name = "losses", nullable = false)
    private int losses;

    @Column(name = "draws", nullable = false)
    private int draws;

    @Column(name = "last_played_at")
    private Instant lastPlayedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "aggregated_stats", columnDefinition = "jsonb")
    private String aggregatedStatsJson;
}
