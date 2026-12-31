package rs.jelena.mes.machine_service.service;

import rs.jelena.mes.machine_service.model.Machine;
import rs.jelena.mes.machine_service.model.MachineRequest;

import java.util.List;

public interface MachineService {
    Machine createMachine(MachineRequest request);
    Machine getMachine(int machineId);
    List<Machine> getAllMachines();
}
