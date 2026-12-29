package rs.jelena.mes.product_service.messaging;

// poruka koju šaljemo kad se proizvod doda, promeni ili obriše
public record ProductEvent(
        int productId, String name, int cycleTimeSeconds
) {
}
