package rs.jelena.mes.product_service.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ProductRequest(
        @NotBlank(message = "Ime je obavezno") @Size(max = 100, message = "Ime može imati najviše 100 znakova") String name,
        @Positive(message = "Vreme ciklusa mora biti veće od 0") int cycleTimeSeconds) {
}
