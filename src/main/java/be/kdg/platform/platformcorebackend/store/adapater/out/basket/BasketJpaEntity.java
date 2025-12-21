package be.kdg.platform.platformcorebackend.store.adapater.out.basket;

import be.kdg.platform.platformcorebackend.store.adapater.out.basketItem.BasketItemJpaEntity;
import be.kdg.platform.platformcorebackend.store.domain.enums.BasketStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
/**
 * JPA entity for basket.
 */
@Entity
@Table(name = "basket", schema = "platform_core_store")
@Getter
@Setter
public class BasketJpaEntity {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    private BasketStatus status;

    @OneToMany(mappedBy = "basket", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BasketItemJpaEntity> items = new ArrayList<>();

    private BigDecimal totalPrice;

}
