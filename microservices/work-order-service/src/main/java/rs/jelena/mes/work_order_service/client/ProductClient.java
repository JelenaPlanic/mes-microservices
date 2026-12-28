package rs.jelena.mes.work_order_service.client;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalancerInterceptor;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import rs.jelena.mes.work_order_service.exception.ProductNotFoundException;
import rs.jelena.mes.work_order_service.exception.ProductServiceUnavailableException;
import rs.jelena.mes.work_order_service.model.ProductDto;

import java.time.Duration;

@Component
public class ProductClient {

    private final RestClient restClient;

    public ProductClient(@Value("${app.product-service.url}") String productServiceUrl,
                         LoadBalancerInterceptor loadBalancer){
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));   // koliko čekam da se javi
        requestFactory.setReadTimeout(Duration.ofSeconds(2));      // koliko čekam odgovor

        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .baseUrl(productServiceUrl)
                .requestInterceptor(loadBalancer)
                .build();
    }

    @CircuitBreaker(name = "product-service", fallbackMethod = "productServiceUnavailable")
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

    private ProductDto productServiceUnavailable(int productId, CallNotPermittedException ex){
        throw new ProductServiceUnavailableException(ex);
    }
}
