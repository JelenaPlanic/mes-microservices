package rs.jelena.mes.work_order_service.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import rs.jelena.mes.work_order_service.entity.WorkOrderEntity;

@Component
public class WorkOrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public WorkOrderEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void workOrderStarted(WorkOrderEntity order) {
        send("work-order.started", order);
    }

    public void workOrderCompleted(WorkOrderEntity order) {
        send("work-order.completed", order);
    }

    public void workOrderCancelled(WorkOrderEntity order) {
        send("work-order.cancelled", order);
    }

    private void send(String routingKey, WorkOrderEntity order) {
        WorkOrderEvent event = new WorkOrderEvent(order.getId(), order.getMachineId()); // napiši pismo
        rabbitTemplate.convertAndSend(RabbitConfig.WORK_ORDER_EXCHANGE, routingKey, event); // gde, reč, pismo
    }
}
