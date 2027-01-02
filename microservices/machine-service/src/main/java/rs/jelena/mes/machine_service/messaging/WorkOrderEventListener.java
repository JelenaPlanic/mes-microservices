package rs.jelena.mes.machine_service.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import rs.jelena.mes.machine_service.entity.MachineEntity;
import rs.jelena.mes.machine_service.repository.MachineRepository;

@Component
public class WorkOrderEventListener {
    private final MachineRepository repository;

    public WorkOrderEventListener(MachineRepository repository){
        this.repository = repository;
    }

    @RabbitListener(queues = RabbitConfig.WORK_ORDER_QUEUE)
    public void onWorkOrderEvent(WorkOrderEvent event, @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String routingKey)
    {
        if(event.machineId() == null){
            return;
        }

        MachineEntity machine = repository.findById(event.machineId()).orElse(null);

        if(machine == null){
            return;
        }
        if(routingKey.equals("work-order.started")){
            machine.startWorking();
        } else{
            machine.release();
        }
        repository.save(machine);
    }
}
