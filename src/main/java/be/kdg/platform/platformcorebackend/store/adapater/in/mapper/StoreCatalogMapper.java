package be.kdg.platform.platformcorebackend.store.adapater.in.mapper;

import be.kdg.platform.platformcorebackend.store.adapater.in.response.storeCatalog.StoreCatalogResponse;
import be.kdg.platform.platformcorebackend.store.domain.valueObjects.StoreCatalogEntry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * MapStruct mapper for converting store catalog entries to response DTOs.
 */
@Mapper
public interface StoreCatalogMapper {
    StoreCatalogMapper INSTANCE = Mappers.getMapper(StoreCatalogMapper.class);

    @Mapping(source = "id.id", target = "id")
    @Mapping(source = "developerId.id", target = "developerId")
    StoreCatalogResponse toResponse(StoreCatalogEntry entry);
}
