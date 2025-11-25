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

@Entity
@Table(name = "basket_item", schema = "platform_core_store")
@Getter
@Setter
public class BasketItemJpaEntity {

    @Id
    @GeneratedValue
    private UUID id;

    // Link to the game catalog
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private StoreCatalogJpaEntity game;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "basket_id", nullable = false)
    private BasketJpaEntity basket;

    // JPA no-args constructor
    protected BasketItemJpaEntity() {}

    // Constructor from catalog + basket
    public BasketItemJpaEntity(StoreCatalogJpaEntity game, BasketJpaEntity basket) {
        this.game = game;
        this.basket = basket;
        this.name = game.getName();       // copy name from catalog
        this.price = game.getPrice();     // copy price from catalog
    }

    // Optional: convenience constructor from domain
    public BasketItemJpaEntity(BasketItem item, StoreCatalogJpaEntity game, BasketJpaEntity basket) {
        this.game = game;
        this.basket = basket;
        this.name = game.getName();
        this.price = game.getPrice();
    }

    public BasketItemJpaEntity(BasketItem i, BasketJpaEntity entity) {
    }
}
