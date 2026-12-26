package service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import rs.jelena.mes.product_service.entity.ProductEntity;
import rs.jelena.mes.product_service.exception.ProductNotFoundException;
import rs.jelena.mes.product_service.model.Product;
import rs.jelena.mes.product_service.model.ProductRequest;
import rs.jelena.mes.product_service.repository.ProductRepository;
import rs.jelena.mes.product_service.ProductServiceImpl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock ProductRepository productRepository;   // lažni
    @InjectMocks
    ProductServiceImpl service;     // pravi

    @Test
    void existingProductIsReturned() {
        ProductEntity entity = new ProductEntity("Osovina", 30);
        ReflectionTestUtils.setField(entity, "id", 1);
        when(productRepository.findById(1)).thenReturn(Optional.of(entity));

        Product result = service.getProduct(1);

        assertEquals("Osovina", result.name());
        assertEquals(30, result.cycleTimeSeconds());
    }

    @Test
    void missingProductThrowsNotFound() {
        when(productRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> service.getProduct(999));
    }

    @Test
    void updateChangesCycleTime() {
        ProductEntity entity = new ProductEntity("Osovina", 30);
        ReflectionTestUtils.setField(entity, "id", 1);
        when(productRepository.findById(1)).thenReturn(Optional.of(entity));
        when(productRepository.save(entity)).thenReturn(entity);

        Product result = service.updateProduct(1, new ProductRequest("Osovina", 25));

        assertEquals(25, result.cycleTimeSeconds());
    }

    @Test
    void missingProductIsNotDeleted() {
        when(productRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> service.deleteProduct(999));

        verify(productRepository, never()).delete(any());
    }
}

