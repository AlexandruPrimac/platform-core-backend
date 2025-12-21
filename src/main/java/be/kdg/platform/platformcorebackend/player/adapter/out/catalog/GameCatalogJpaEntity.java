package be.kdg.platform.platformcorebackend.player.adapter.out.catalog;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;
/**
 * JPA entity for game catalog.
 */

@Entity
@Table(name = "game_catalog", schema = "platform_core_player")
@Getter
@Setter
@NoArgsConstructor
public class GameCatalogJpaEntity {

    @Id
    @Column(name = "game_id", nullable = false, updatable = false)
    private UUID gameId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", length = 4000)
    private String description;

    @Column(name = "icon_url")
    private String iconUrl;

    @Column(name = "host_url")
    private String hostUrl;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "genre")
    private String genre;

    @Column(name = "inbound_channel")
    private String inboundChannel;

    @Column(name = "outbound_channel")
    private String outboundChannel;

    @Column(name = "external_acl", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean externalAcl = false;
}
