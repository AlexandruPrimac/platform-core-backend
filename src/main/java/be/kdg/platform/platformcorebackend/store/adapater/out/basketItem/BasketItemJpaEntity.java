package be.kdg.platform.platformcorebackend.store.adapater.out.basketItem;

import be.kdg.platform.platformcorebackend.store.adapater.out.basket.BasketJpaEntity;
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

    @Column(nullable = false)
    private UUID gameId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "basket_id", nullable = false)
    private BasketJpaEntity basket;

    // JPA no-args constructor
    protected BasketItemJpaEntity() {}

    // 4-arg constructor
    public BasketItemJpaEntity(UUID gameId, String name, BigDecimal price, BasketJpaEntity basket) {
        this.gameId = gameId;
        this.name = name;
        this.price = price;
        this.basket = basket;
    }

    // Optional: convenience constructor from domain
    public BasketItemJpaEntity(BasketItem item, BasketJpaEntity basket) {
        this.gameId = item.getGameId().id();
        this.name = item.getName();
        this.price = item.getPrice();
        this.basket = basket;
    }
}
