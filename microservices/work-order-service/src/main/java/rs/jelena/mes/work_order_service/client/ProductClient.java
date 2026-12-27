package rs.jelena.mes.work_order_service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalancerInterceptor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import rs.jelena.mes.work_order_service.exception.ProductNotFoundException;
import rs.jelena.mes.work_order_service.exception.ProductServiceUnavailableException;
import rs.jelena.mes.work_order_service.model.ProductDto;

@Component
public class ProductClient {

    private final RestClient restClient;

    public ProductClient(@Value("${app.product-service.url}") String productServiceUrl,
                         LoadBalancerInterceptor loadBalancer){
        this.restClient = RestClient.builder().baseUrl(productServiceUrl)
                .requestInterceptor(loadBalancer).build();
    }

    public ProductDto getProduct(int productId){
        try{
            return restClient.get()
                    .uri("/products/{id}", productId)
                    .retrieve()
                    .body(ProductDto.class);
        }
        catch (HttpClientErrorException.NotFound ex) {
            throw new ProductNotFoundException(productId);
        }
        catch (ResourceAccessException | IllegalStateException ex) {
            throw new ProductServiceUnavailableException(ex);
        }
    }
}
