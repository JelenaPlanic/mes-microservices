package rs.jelena.mes.work_order_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import rs.jelena.mes.work_order_service.model.WorkOrder;
import rs.jelena.mes.work_order_service.service.WorkOrderService;

@RestController
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService){
        this.workOrderService = workOrderService;
    }

    // GET http://localhost:7002/work-order/1
    @GetMapping("/work-order/{id}")
    public WorkOrder getWorkOrder(@PathVariable int id){
        return workOrderService.getWorkOrder(id);
    }
}
