package com.example.EcommerceApplication;

import com.example.EcommerceApplication.mapper.ProductMapper;
import com.example.EcommerceApplication.model.dto.ProductDto;
import com.example.EcommerceApplication.model.entity.ProductEntity;
import com.example.EcommerceApplication.repository.ProductRepository;
import com.example.EcommerceApplication.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductService productService;

    // ---------------- SAVE ----------------
    @Test
    void save_success() {
        ProductDto dto = new ProductDto(1L, "Laptop", 2000.0);
        ProductEntity entity = new ProductEntity(1L, "Laptop", 2000.0);

        when(productMapper.toEntity(dto)).thenReturn(entity);
        when(productRepository.save(entity)).thenReturn(entity);
        when(productMapper.toDto(entity)).thenReturn(dto);

        ProductDto result = productService.save(dto);

        assertNotNull(result);
        assertEquals("Laptop", result.getProductName());

        verify(productRepository).save(entity);
    }

    // ---------------- FIND BY ID SUCCESS ----------------
    @Test
    void findById_success() {
        Long id = 1L;

        ProductEntity entity = new ProductEntity(id, "Phone", 1000.0);
        ProductDto dto = new ProductDto(id, "Phone", 1000.0);

        when(productRepository.findById(id)).thenReturn(Optional.of(entity));
        when(productMapper.toDto(entity)).thenReturn(dto);

        ProductDto result = productService.findById(id);

        assertNotNull(result);
        assertEquals("Phone", result.getProductName());

        verify(productRepository).findById(id);
    }

    // ---------------- FIND BY ID NOT FOUND ----------------
    @Test
    void findById_notFound() {
        Long id = 1L;

        when(productRepository.findById(id)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> productService.findById(id));

        assertEquals("Product not found", ex.getMessage());
    }

    // ---------------- UPDATE SUCCESS ----------------
    @Test
    void update_success() {
        Long id = 1L;

        ProductDto dto = new ProductDto(id, "Updated", 1500.0);
        ProductEntity existing = new ProductEntity(id, "Old", 1000.0);
        ProductEntity updated = new ProductEntity(id, "Updated", 1500.0);

        when(productRepository.findById(id)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(updated);
        when(productMapper.toDto(updated)).thenReturn(dto);

        ProductDto result = productService.update(dto, id);

        assertNotNull(result);
        assertEquals("Updated", result.getProductName());
        assertEquals(1500.0, result.getPrice());

        verify(productRepository).save(existing);
    }

    // ---------------- UPDATE NOT FOUND ----------------
    @Test
    void update_notFound() {
        Long id = 1L;
        ProductDto dto = new ProductDto(id, "Test", 100.0);

        when(productRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> productService.update(dto, id));
    }

    // ---------------- DELETE ----------------
    @Test
    void delete_success() {
        Long id = 1L;

        String result = productService.delete(id);

        assertEquals("Deleted successfully", result);
        verify(productRepository).deleteById(id);
    }

    // ---------------- FIND ALL ----------------
    @Test
    void findAll_success() {
        ProductEntity e1 = new ProductEntity(1L, "A", 10.0);
        ProductEntity e2 = new ProductEntity(2L, "B", 20.0);

        ProductDto d1 = new ProductDto(1L, "A", 10.0);
        ProductDto d2 = new ProductDto(2L, "B", 20.0);

        when(productRepository.findAll()).thenReturn(List.of(e1, e2));
        when(productMapper.toDto(e1)).thenReturn(d1);
        when(productMapper.toDto(e2)).thenReturn(d2);

        List<ProductDto> result = productService.findAll();

        assertEquals(2, result.size());
        assertEquals("A", result.get(0).getProductName());

        verify(productRepository).findAll();
    }

    // ---------------- FIND ALL EMPTY ----------------
    @Test
    void findAll_empty() {
        when(productRepository.findAll()).thenReturn(List.of());

        List<ProductDto> result = productService.findAll();

        assertTrue(result.isEmpty());
    }
}