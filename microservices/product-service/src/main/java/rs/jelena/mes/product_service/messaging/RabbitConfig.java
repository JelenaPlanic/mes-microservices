package rs.jelena.mes.product_service.messaging;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;


@Configuration
public class RabbitConfig {

    public static final String PRODUCT_EXCHANGE = "products";

    @Bean
    TopicExchange productExchange(){
        return new TopicExchange(PRODUCT_EXCHANGE);
    }

    @Bean
    JacksonJsonMessageConverter jsonMessageConverter(){
        return  new JacksonJsonMessageConverter();
    }
}
