package be.kdg.platform.platformcorebackend.store.adapater.out.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StoreCatalogJpaRepository extends JpaRepository<StoreCatalogJpaEntity, UUID> {

    List<StoreCatalogJpaEntity> findByNameContainingIgnoreCase(String namePart);
}
