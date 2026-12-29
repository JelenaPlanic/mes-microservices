package rs.jelena.mes.work_order_service.messaging;


import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import rs.jelena.mes.work_order_service.entity.ProductCopyEntity;
import rs.jelena.mes.work_order_service.repository.ProductCopyRepository;

@Component
public class ProductEventListener {
    private final ProductCopyRepository repository;

    public ProductEventListener(ProductCopyRepository repository){
        this.repository = repository;
    }

    @RabbitListener(queues = RabbitConfig.PRODUCT_QUEUE)
    public void onProductEvent(ProductEvent event, @Header(AmqpHeaders.RECEIVED_ROUTING_KEY)
    String routingKey){

        boolean active = !routingKey.equals("product.deleted");
        ProductCopyEntity copy = new ProductCopyEntity(event.productId(), event.name(),
                event.cycleTimeSeconds(), active);

        repository.save(copy);

    }
}
