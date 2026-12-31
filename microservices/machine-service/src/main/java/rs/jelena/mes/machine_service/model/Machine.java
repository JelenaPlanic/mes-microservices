package rs.jelena.mes.machine_service.model;

public record Machine(
        int machineId, String name, MachineStatus status
) {
}
