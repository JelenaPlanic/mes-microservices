package rs.jelena.mes.product_service.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import rs.jelena.mes.product_service.entity.ProductEntity;

@Component
public class ProductEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public ProductEventPublisher(RabbitTemplate rabbitTemplate){
        this.rabbitTemplate = rabbitTemplate;
    }

    public void productCreated(ProductEntity product){
        send("product.created", product);
    }

    public void productUpdated(ProductEntity product){
        send("product.updated", product);
    }

    public void productDeleted(ProductEntity product){
        send("product.deleted", product);
    }

    private void send(String routingKey, ProductEntity product){
        ProductEvent event = new ProductEvent(product.getId(), product.getName(), product.getCycleTimeSeconds());

        rabbitTemplate.convertAndSend(RabbitConfig.PRODUCT_EXCHANGE, routingKey, event);
    }
}
