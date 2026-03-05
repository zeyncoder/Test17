package com.example.EcommerceApplication.mapper;
import com.example.EcommerceApplication.model.dto.ProductDto;
import com.example.EcommerceApplication.model.entity.ProductEntity;
 import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")

public interface ProductMapper {
    @Mapping(source = "productName", target = "name")
    ProductEntity toEntity(ProductDto Dto);
@Mapping(source="name",target="productName")
    ProductDto toDto(ProductEntity entity);


}
