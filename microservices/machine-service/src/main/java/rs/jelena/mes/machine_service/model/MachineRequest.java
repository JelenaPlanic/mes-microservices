package rs.jelena.mes.machine_service.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MachineRequest(

        @NotBlank(message = "Naziv je obavezan")
        @Size(max = 100, message = "Naziv moze najvise imati 100 karaktera")
        String name
) {
}
