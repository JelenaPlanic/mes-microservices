package rs.jelena.mes.machine_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.jelena.mes.machine_service.entity.MachineEntity;

public interface MachineRepository extends JpaRepository<MachineEntity, Integer> {
}
