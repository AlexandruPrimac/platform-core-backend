package be.kdg.platform.platformcorebackend.store.adapater.out.basketItem;

import be.kdg.platform.platformcorebackend.store.adapater.out.basket.BasketJpaEntity;
import be.kdg.platform.platformcorebackend.store.adapater.out.catalog.StoreCatalogJpaEntity;
import be.kdg.platform.platformcorebackend.store.domain.entities.BasketItem;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;
/**
 * JPA entity for basket item.
 */
@Entity
@Table(name = "basket_item", schema = "platform_core_store")
@Getter
@Setter
public class BasketItemJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "game_id", nullable = false)
    private UUID gameId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private String iconUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "basket_id", nullable = false)
    private BasketJpaEntity basket;

    public BasketItemJpaEntity() {
        // JPA only
    }
}
