package be.kdg.platform.platformcorebackend.gameRegistry.adapter.out.game;

import be.kdg.platform.platformcorebackend.gameRegistry.domain.enums.GameStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * JPA entity representing a game in the Game Registry database.
 * <p>
 * Stores game metadata including developer information, status, and messaging configuration.
 */
@Entity
@Table(name = "games", schema = "platform_core_game_registry")
@Getter
@Setter
@NoArgsConstructor
public class GameJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID developerId;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(length = 4000, nullable = false)
    private String rules;

    private String genre;
    private String iconUrl;
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GameStatus status;

    @Column(name = "inbound_channel")
    private String inboundChannel;

    @Column(name = "outbound_channel")
    private String outboundChannel;

    @Column(name = "external_acl", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean externalAcl = false;

    @Column(name = "host_url")
    private String hostUrl;
}