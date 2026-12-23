package rs.jelena.mes.work_order_service.service;


import rs.jelena.mes.work_order_service.model.WorkOrder;
import rs.jelena.mes.work_order_service.model.WorkOrderRequest;

import java.util.List;

public interface WorkOrderService {
    WorkOrder getWorkOrder(int workOrder);
    WorkOrder createWorkOrder(WorkOrderRequest request);
    List<WorkOrder> getAllWorkOrders();
    WorkOrder startWorkOrder(int workOrderId);
    WorkOrder completeWorkOrder(int workOrderId);
    WorkOrder cancelWorkOrder(int workOrderId);
}
