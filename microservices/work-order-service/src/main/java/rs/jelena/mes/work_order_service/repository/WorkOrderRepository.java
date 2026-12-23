package rs.jelena.mes.work_order_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.jelena.mes.work_order_service.entity.WorkOrderEntity;

public interface WorkOrderRepository extends JpaRepository<WorkOrderEntity, Integer> {
}
