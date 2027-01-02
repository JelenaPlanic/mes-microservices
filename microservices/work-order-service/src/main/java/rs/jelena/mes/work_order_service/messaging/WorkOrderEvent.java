package rs.jelena.mes.work_order_service.messaging;

public record WorkOrderEvent(
        int workOrderId, Integer machineId
) {
}
