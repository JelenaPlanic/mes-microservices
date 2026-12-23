package rs.jelena.mes.work_order_service.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import rs.jelena.mes.work_order_service.model.WorkOrder;
import rs.jelena.mes.work_order_service.model.WorkOrderRequest;
import rs.jelena.mes.work_order_service.service.WorkOrderService;

import java.net.URI;
import java.util.List;

@RestController
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService){
        this.workOrderService = workOrderService;
    }

    // GET http://localhost:7002/work-order/1
    @GetMapping("/work-orders/{id}")
    public ResponseEntity<WorkOrder> getWorkOrder(@PathVariable int id){
        return ResponseEntity.ok(workOrderService.getWorkOrder(id));
    }
    @GetMapping("/work-orders")
    public ResponseEntity<List<WorkOrder>> getAllWorkOrders(){
        return ResponseEntity.ok(workOrderService.getAllWorkOrders());
    }

    @PostMapping("/work-orders")
    public ResponseEntity<WorkOrder> createWorkOrder(@Valid @RequestBody WorkOrderRequest request){
        WorkOrder created = workOrderService.createWorkOrder(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.workOrderId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/work-orders/{id}/start")
    public ResponseEntity<WorkOrder> startWorkOrder(@PathVariable int id)
    {
        return ResponseEntity.ok(workOrderService.startWorkOrder(id));
    }

    @PutMapping("/work-orders/{id}/complete")
    public ResponseEntity<WorkOrder> completeWorkOrder(@PathVariable int id)
    {
        return ResponseEntity.ok(workOrderService.completeWorkOrder(id));
    }

    @PutMapping("/work-orders/{id}/cancel")
    public ResponseEntity<WorkOrder> cancelWorkOrder(@PathVariable int id)
    {
        return ResponseEntity.ok(workOrderService.cancelWorkOrder(id));
    }
}
