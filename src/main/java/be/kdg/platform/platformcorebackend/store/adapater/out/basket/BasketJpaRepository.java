package be.kdg.platform.platformcorebackend.store.adapater.out.basket;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
/**
 * Repository interface for basket jpa persistence.
 */
public interface BasketJpaRepository extends JpaRepository<BasketJpaEntity, UUID> {
}
