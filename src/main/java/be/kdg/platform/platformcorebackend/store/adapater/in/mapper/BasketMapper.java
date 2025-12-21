package be.kdg.platform.platformcorebackend.store.adapater.in.mapper;

import be.kdg.platform.platformcorebackend.store.adapater.in.response.basket.BasketItemResponse;
import be.kdg.platform.platformcorebackend.store.adapater.in.response.basket.BasketResponse;
import be.kdg.platform.platformcorebackend.store.domain.aggregate.Basket;
import be.kdg.platform.platformcorebackend.store.domain.entities.BasketItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * MapStruct mapper for converting Basket domain objects to response DTOs.
 */
@Mapper
public interface BasketMapper {

    BasketMapper INSTANCE = Mappers.getMapper(BasketMapper.class);

    // map Basket aggregate to response
    @Mapping(target = "basketId", source = "id.id")
    @Mapping(target = "totalPrice", source = "totalPrice.amount")
    @Mapping(target = "status", expression = "java(basket.getStatus().name())")
    @Mapping(target = "items", source = "items")
    BasketResponse toResponse(Basket basket);

    // map BasketItem aggregate to response DTO
    @Mapping(target = "gameId", source = "gameId.id")
    @Mapping(target = "iconUrl", source = "iconUrl")
    BasketItemResponse toItemResponse(BasketItem item);

    List<BasketItemResponse> toItemResponseList(List<BasketItem> items);
}
