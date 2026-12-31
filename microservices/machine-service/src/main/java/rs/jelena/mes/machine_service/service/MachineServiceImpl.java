package rs.jelena.mes.machine_service.service;

import org.springframework.stereotype.Service;
import rs.jelena.mes.machine_service.entity.MachineEntity;
import rs.jelena.mes.machine_service.exception.MachineNotFoundException;
import rs.jelena.mes.machine_service.model.Machine;
import rs.jelena.mes.machine_service.model.MachineRequest;
import rs.jelena.mes.machine_service.model.MachineStatus;
import rs.jelena.mes.machine_service.repository.MachineRepository;

import java.util.List;

@Service
public class MachineServiceImpl implements MachineService {

    private final MachineRepository repository;

    public MachineServiceImpl(MachineRepository repository){
        this.repository = repository;
    }
    @Override
    public Machine createMachine(MachineRequest request) {
        MachineEntity entity = new MachineEntity(request.name());
        MachineEntity saved = repository.save(entity);
        return toMachine(saved);
    }

    @Override
    public Machine getMachine(int machineId) {
        MachineEntity entity = repository.findById(machineId)
                .orElseThrow(() -> new MachineNotFoundException(machineId));
        return toMachine(entity);
    }

    @Override
    public List<Machine> getAllMachines() {
        return repository.findAll()
                .stream()
                .map(this::toMachine)
                .toList();
    }

    private Machine toMachine(MachineEntity entity){
       return  new Machine(entity.getId(), entity.getName(), entity.getStatus());
    }
}
