package rs.jelena.mes.work_order_service.messaging;

public record ProductEvent(
        int productId,
        String name,
        int cycleTimeSeconds
) {
}
