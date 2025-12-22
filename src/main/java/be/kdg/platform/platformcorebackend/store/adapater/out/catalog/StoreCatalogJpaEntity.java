package be.kdg.platform.platformcorebackend.store.adapater.out.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;
/**
 * JPA entity for store catalog.
 */

@Entity
@Table(name = "store_catalog", schema = "platform_core_store")
@Getter
@Setter
@NoArgsConstructor
public class StoreCatalogJpaEntity {

    @Id
    @Column(name = "game_id", nullable = false, updatable = false)
    private UUID gameId;

    @Column(name = "developer_id", nullable = false, updatable = false)
    private UUID developerId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", length = 4000)
    private String description;

    @Column(name = "rules", length = 4000)
    private String rules;

    @Column(name = "icon_url")
    private String iconUrl;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "genre")
    private String genre;

    @Column(name = "active", nullable = false)
    private boolean active;
}
