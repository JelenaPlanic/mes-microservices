package rs.jelena.mes.product_service.model;

public record Product(
        int productId,
        String name,
        int cycleTimeSeconds // vreme ciklusa u sekundama
) {
}
