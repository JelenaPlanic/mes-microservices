package rs.jelena.mes.work_order_service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import rs.jelena.mes.work_order_service.model.ProductDto;

@Component
public class ProductClient {

    private final RestClient restClient;

    public  ProductClient(@Value("${app.product-service.url}") String productServiceUrl){
        this.restClient = RestClient.create(productServiceUrl);
    }

    public ProductDto getProduct(int productId){
        return restClient.get()
                .uri("/products/{id}", productId)
                .retrieve()
                .body(ProductDto.class);
    }
}
