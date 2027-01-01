package rs.jelena.mes.work_order_service.model;

// radni nalog koji vracam korisniku
public record WorkOrder(
        int workOrderId,
        int productId,
        String productName,
        int quantity,
        int plannedTimeSeconds, // quantity x cycleTimeSeconds
        Integer machineId,
        WorkOrderStatus status) {
}
