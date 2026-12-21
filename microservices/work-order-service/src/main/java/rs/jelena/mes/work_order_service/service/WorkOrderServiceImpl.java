package rs.jelena.mes.work_order_service.service;

import org.springframework.stereotype.Service;
import rs.jelena.mes.work_order_service.client.ProductClient;
import rs.jelena.mes.work_order_service.model.ProductDto;
import rs.jelena.mes.work_order_service.model.WorkOrder;

@Service
public class WorkOrderServiceImpl implements WorkOrderService{

    private final ProductClient productClient;

    public WorkOrderServiceImpl(ProductClient productClient){
        this.productClient = productClient;
    }
    @Override
    public WorkOrder getWorkOrder(int workOrderId) {
       int productId = 1;
       int quantity = 100;

        // Sinhroni poziv ka product-service-u
        ProductDto productDto = productClient.getProduct(productId);

        // Poslovna logika: planirano vreme = količina x vreme ciklusa
        int plannedTime = quantity * productDto.cycleTimeSeconds();

        return new WorkOrder(workOrderId, productId, productDto.name(), quantity, plannedTime);
    }
}
