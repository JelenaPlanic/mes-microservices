package rs.jelena.mes.work_order_service.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import rs.jelena.mes.work_order_service.client.ProductClient;
import rs.jelena.mes.work_order_service.entity.ProductCopyEntity;
import rs.jelena.mes.work_order_service.entity.WorkOrderEntity;
import rs.jelena.mes.work_order_service.exception.ProductNotFoundException;
import rs.jelena.mes.work_order_service.exception.WorkOrderNotFoundException;
import rs.jelena.mes.work_order_service.messaging.WorkOrderEventPublisher;
import rs.jelena.mes.work_order_service.model.*;
import rs.jelena.mes.work_order_service.repository.ProductCopyRepository;
import rs.jelena.mes.work_order_service.repository.WorkOrderRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkOrderServiceImplTest {

    @Mock WorkOrderRepository workOrderRepository;       // lažni
    @Mock ProductClient productClient;                   // lažni telefon
    @Mock ProductCopyRepository productCopyRepository;   // lažne kopije
    @Mock WorkOrderEventPublisher eventPublisher;        // lažni poštar
    @InjectMocks WorkOrderServiceImpl service;           // pravi, dobija lažne

    @Test
    void createCalculatesPlannedTime() {
        WorkOrderEntity saved = new WorkOrderEntity(1, 200,1);
        ReflectionTestUtils.setField(saved, "id", 1);
        when(productClient.getProduct(1)).thenReturn(new ProductDto(1, "Vođica", 45));
        when(workOrderRepository.save(any())).thenReturn(saved);

        WorkOrder result = service.createWorkOrder(new WorkOrderRequest(1, 200,1));

        assertEquals(9000, result.plannedTimeSeconds());   // 200 x 45
        assertEquals("Vođica", result.productName());
    }

    @Test
    void orderIsNotSavedWhenProductDoesNotExist() {
        when(productClient.getProduct(999)).thenThrow(new ProductNotFoundException(999));

        assertThrows(ProductNotFoundException.class,
                () -> service.createWorkOrder(new WorkOrderRequest(999, 10,1)));

        verify(workOrderRepository, never()).save(any());   // u bazu ništa nije otišlo
    }

    @Test
    void missingOrderThrowsNotFound() {
        when(workOrderRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(WorkOrderNotFoundException.class, () -> service.getWorkOrder(999));
    }

    @Test   //ima kopiju, pa ne zove product-service
    void orderIsReadFromCopyWithoutCallingProductService() {
        WorkOrderEntity order = new WorkOrderEntity(1, 10,1);
        ReflectionTestUtils.setField(order, "id", 7);
        when(workOrderRepository.findById(7)).thenReturn(Optional.of(order));
        when(productCopyRepository.findById(1))
                .thenReturn(Optional.of(new ProductCopyEntity(1, "Matica", 12, true)));

        WorkOrder result = service.getWorkOrder(7);

        assertEquals("Matica", result.productName());
        verify(productClient, never()).getProduct(1);
    }

    @Test   // novo: nema kopije, pa pita product-service
    void productServiceIsCalledWhenCopyIsMissing() {
        WorkOrderEntity order = new WorkOrderEntity(1, 10,1);
        ReflectionTestUtils.setField(order, "id", 7);
        when(workOrderRepository.findById(7)).thenReturn(Optional.of(order));
        when(productCopyRepository.findById(1)).thenReturn(Optional.empty());
        when(productClient.getProduct(1)).thenReturn(new ProductDto(1, "Osovina", 30));

        assertEquals("Osovina", service.getWorkOrder(7).productName());
    }

    @Test   // pokrenut nalog šalje pismo
    void startedOrderSendsMessage() {
        WorkOrderEntity order = prepareOrder();

        service.startWorkOrder(7);

        verify(eventPublisher).workOrderStarted(order);
    }

    @Test   // planiran nalog ne drži mašinu, pa nema pisma
    void cancelledPlannedOrderSendsNoMessage() {
        prepareOrder();

        service.cancelWorkOrder(7);

        verify(eventPublisher, never()).workOrderCancelled(any());
    }

    @Test   // nalog u toku drži mašinu, pa pismo mora da ode
    void cancelledRunningOrderSendsMessage() {
        WorkOrderEntity order = prepareOrder();
        order.start();

        service.cancelWorkOrder(7);

        verify(eventPublisher).workOrderCancelled(order);
    }

    private WorkOrderEntity prepareOrder() {
        WorkOrderEntity order = new WorkOrderEntity(1, 10, 1);
        ReflectionTestUtils.setField(order, "id", 7);
        when(workOrderRepository.findById(7)).thenReturn(Optional.of(order));
        when(workOrderRepository.save(order)).thenReturn(order);
        when(productCopyRepository.findById(1))
                .thenReturn(Optional.of(new ProductCopyEntity(1, "Matica", 12, true)));
        return order;
    }
}
