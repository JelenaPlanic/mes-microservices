package rs.jelena.mes.machine_service.messaging;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.Queue;

@Configuration
public class RabbitConfig {

    public static final String WORK_ORDER_QUEUE = "machine-service.work-orders";

    @Bean
    Queue workOrderQueue(){
        return new Queue(WORK_ORDER_QUEUE);
    }

    @Bean
    TopicExchange workOrderExchange(){
        return new TopicExchange("work-orders");
    }

    @Bean
    Binding workOrderBinding(Queue workOrderQueue, TopicExchange workOrderExchange){
       return BindingBuilder.bind(workOrderQueue).to(workOrderExchange).with("work-order.*");
    }

    @Bean   // JSON u objekat
    JacksonJsonMessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
