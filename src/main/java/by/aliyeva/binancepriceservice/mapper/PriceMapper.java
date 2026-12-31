package by.aliyeva.binancepriceservice.mapper;

import by.aliyeva.binancepriceservice.model.dto.PriceDto;
import by.aliyeva.binancepriceservice.model.entity.Price;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants.ComponentModel;

@Mapper(componentModel = ComponentModel.SPRING)
public interface PriceMapper {

  @BeanMapping(ignoreUnmappedSourceProperties = "id")
  PriceDto toDto(Price price);

  Price toEntity(PriceDto dto);
}
