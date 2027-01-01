package rs.jelena.mes.work_order_service.model;

import jakarta.validation.constraints.Positive;

public record WorkOrderRequest(
        @Positive(message = "Proizvod je obavezan")
        int productId,
        @Positive(message = "Količina mora biti veća od 0")
        int quantity,
        @Positive(message = "Mašina je obavezna")
        int machineId) {
}
