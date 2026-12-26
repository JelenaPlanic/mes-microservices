package rs.jelena.mes.work_order_service.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import rs.jelena.mes.work_order_service.client.ProductClient;
import rs.jelena.mes.work_order_service.entity.WorkOrderEntity;
import rs.jelena.mes.work_order_service.exception.ProductNotFoundException;
import rs.jelena.mes.work_order_service.exception.WorkOrderNotFoundException;
import rs.jelena.mes.work_order_service.model.*;
import rs.jelena.mes.work_order_service.repository.WorkOrderRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkOrderServiceImplTest {

    @Mock WorkOrderRepository workOrderRepository;   // lažni
    @Mock ProductClient productClient;               // lažni
    @InjectMocks WorkOrderServiceImpl service;       // pravi, dobija lažne

    @Test
    void createCalculatesPlannedTime() {
        WorkOrderEntity saved = new WorkOrderEntity(1, 200);
        ReflectionTestUtils.setField(saved, "id", 1);   // baze nema, pa broj dajemo mi
        when(productClient.getProduct(1)).thenReturn(new ProductDto(1, "Vođica", 45));
        when(workOrderRepository.save(any())).thenReturn(saved);

        WorkOrder result = service.createWorkOrder(new WorkOrderRequest(1, 200));

        assertEquals(9000, result.plannedTimeSeconds());   // 200 x 45
        assertEquals("Vođica", result.productName());
    }

    @Test
    void orderIsNotSavedWhenProductDoesNotExist() {
        when(productClient.getProduct(999)).thenThrow(new ProductNotFoundException(999));

        assertThrows(ProductNotFoundException.class,
                () -> service.createWorkOrder(new WorkOrderRequest(999, 10)));

        verify(workOrderRepository, never()).save(any());   // u bazu ništa nije otišlo
    }

    @Test
    void missingOrderThrowsNotFound() {
        when(workOrderRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(WorkOrderNotFoundException.class, () -> service.getWorkOrder(999));
    }
}
