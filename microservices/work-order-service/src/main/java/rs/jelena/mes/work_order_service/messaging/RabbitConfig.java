package rs.jelena.mes.work_order_service.messaging;


import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String PRODUCT_QUEUE = "work-order-service.products";
    public  static  final String WORK_ORDER_EXCHANGE = "work-orders";

    @Bean
    Queue productQueue(){
      return new Queue(PRODUCT_QUEUE);
    }

    @Bean
    TopicExchange productExchange(){
        return new TopicExchange("products");
    }

    @Bean
    Binding productBinding(Queue productQueue, TopicExchange productExchange){
        return BindingBuilder.bind(productQueue).to(productExchange).with("product.*");
    }

    @Bean   // JSON pretvaraj nazad u objekat
    JacksonJsonMessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    TopicExchange workOrderExchange(){
        return new TopicExchange(WORK_ORDER_EXCHANGE);
    }





}
