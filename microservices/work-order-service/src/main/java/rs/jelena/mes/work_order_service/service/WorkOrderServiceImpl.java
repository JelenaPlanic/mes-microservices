package rs.jelena.mes.work_order_service.service;

import org.springframework.stereotype.Service;
import rs.jelena.mes.work_order_service.client.ProductClient;
import rs.jelena.mes.work_order_service.entity.WorkOrderEntity;
import rs.jelena.mes.work_order_service.exception.WorkOrderNotFoundException;
import rs.jelena.mes.work_order_service.messaging.WorkOrderEventPublisher;
import rs.jelena.mes.work_order_service.model.ProductDto;
import rs.jelena.mes.work_order_service.model.WorkOrder;
import rs.jelena.mes.work_order_service.model.WorkOrderRequest;
import rs.jelena.mes.work_order_service.model.WorkOrderStatus;
import rs.jelena.mes.work_order_service.repository.ProductCopyRepository;
import rs.jelena.mes.work_order_service.repository.WorkOrderRepository;

import java.util.List;

@Service
public class WorkOrderServiceImpl implements WorkOrderService{

    private final ProductClient productClient;
    private final WorkOrderRepository workOrderRepository;
    private final ProductCopyRepository productCopyRepository;
    private final WorkOrderEventPublisher eventPublisher;

    public WorkOrderServiceImpl(WorkOrderRepository workOrderRepository,
                                ProductClient productClient,
                                ProductCopyRepository productCopyRepository,
                                WorkOrderEventPublisher eventPublisher){
        this.workOrderRepository = workOrderRepository;
        this.productClient = productClient;
        this.productCopyRepository = productCopyRepository;
        this.eventPublisher = eventPublisher;
    }
    @Override
    public WorkOrder getWorkOrder(int workOrderId) {
      WorkOrderEntity entity = findEntity(workOrderId);
      return toWorkOrder(entity, findProduct(entity.getProductId()));
    }

    @Override
    public WorkOrder createWorkOrder(WorkOrderRequest request) {
       ProductDto product = productClient.getProduct(request.productId()); // REST call
         WorkOrderEntity saved = workOrderRepository.save(new WorkOrderEntity(request.productId(), request.quantity(),
                 request.machineId()));
        return toWorkOrder(saved, product);
    }

    // N+1
    @Override
    public List<WorkOrder> getAllWorkOrders() {
        return workOrderRepository.findAll()
                .stream()
                .map(entity -> toWorkOrder(entity, findProduct(entity.getProductId())) )
                .toList();
    }

    @Override
    public WorkOrder startWorkOrder(int workOrderId) {
        WorkOrderEntity entity = findEntity(workOrderId);
        ProductDto product = findProduct(entity.getProductId());
        entity.start();

        WorkOrderEntity saved = workOrderRepository.save(entity); //UPDATE
        eventPublisher.workOrderStarted(saved);
        return toWorkOrder(entity, product);
    }

    @Override
    public WorkOrder completeWorkOrder(int workOrderId) {
        WorkOrderEntity entity = findEntity(workOrderId);
        ProductDto product =findProduct(entity.getProductId());
        entity.complete();

        WorkOrderEntity saved = workOrderRepository.save(entity); //UPDATE
        eventPublisher.workOrderCompleted(saved);
        return toWorkOrder(entity, product);
    }

    @Override
    public WorkOrder cancelWorkOrder(int workOrderId) {
        WorkOrderEntity entity = findEntity(workOrderId);
        ProductDto product = findProduct(entity.getProductId());
        boolean wasRunning = entity.getStatus() == WorkOrderStatus.IN_PROGRESS;
        entity.cancel();

        WorkOrderEntity saved = workOrderRepository.save(entity); //UPDATE
        if(wasRunning){
            eventPublisher.workOrderCancelled(saved);
        }
        return toWorkOrder(entity, product);
    }

    private  WorkOrder toWorkOrder(WorkOrderEntity entity, ProductDto productDto){
        int plannedTime = entity.getQuantity() * productDto.cycleTimeSeconds();
        WorkOrder workOrder = new WorkOrder(entity.getId(), entity.getProductId(), productDto.name(), entity.getQuantity(),
                plannedTime,entity.getMachineId(), entity.getStatus());
        return workOrder;
    }

    private WorkOrderEntity findEntity(int workOrderId){
        return workOrderRepository.findById(workOrderId)
                .orElseThrow(()-> new WorkOrderNotFoundException(workOrderId));
    }

    private ProductDto findProduct(int id){
        return  productCopyRepository.findById(id)
                .map(copy -> new ProductDto(copy.getProductId(), copy.getName(),
                        copy.getCycleTimeSeconds()))
                .orElseGet(()-> productClient.getProduct(id));
    }
}
