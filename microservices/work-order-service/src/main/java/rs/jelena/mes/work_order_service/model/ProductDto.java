package rs.jelena.mes.work_order_service.model;

// kopija podataka o proizvodu koji dobijam od product service
public record ProductDto(int productId, String name, int cycleTimeSeconds) {
}
