package be.kdg.platform.platformcorebackend.store.adapater.out.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;
/**
 * Repository interface for store catalog jpa persistence.
 */

public interface StoreCatalogJpaRepository extends JpaRepository<StoreCatalogJpaEntity, UUID> {
    List<StoreCatalogJpaEntity> findByActiveTrue();
}
