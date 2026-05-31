package com.example.EcommerceApplication.service;

import com.example.EcommerceApplication.mapper.ProductMapper;
import com.example.EcommerceApplication.model.dto.ProductDto;
import com.example.EcommerceApplication.model.entity.ProductEntity;
import com.example.EcommerceApplication.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.example.EcommerceApplication.con.Const.PRODUCTS_CACHE;

@Slf4j
@Service
@CacheConfig(cacheNames = PRODUCTS_CACHE) // products
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository,
                          ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }


    @CacheEvict(allEntries = true)
    public ProductDto save(ProductDto dto) {
        ProductEntity entity = productMapper.toEntity(dto);
        ProductEntity saved = productRepository.save(entity);
        return productMapper.toDto(saved);
    }


    @Cacheable(
            key = "#id",
            unless = "#result != null && #result.price == 0"
    )
    public ProductDto findById(Long id) {
        log.info("Finding product by id from database {}", id);
        System.out.println("get product by id " + id);
        return productRepository.findById(id)
                .map(productMapper::toDto)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }


    @CacheEvict(allEntries = true)
    public ProductDto update(ProductDto dto, Long id) {

        ProductEntity entity = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        entity.setName(dto.getProductName());
        entity.setPrice(dto.getPrice());

        ProductEntity updated = productRepository.save(entity);

        return productMapper.toDto(updated);
    }


    @CacheEvict(allEntries = true)
    public String delete(Long id) {

        productRepository.deleteById(id);
        return "Deleted successfully";
    }


    @Cacheable(
            value = "products",
            key = "'all'",
            unless = "#result.isEmpty()"
    )
    public List<ProductDto> findAll() {

        return productRepository.findAll()
                .stream()
                .map(productMapper::toDto)
                .toList();
    }
}