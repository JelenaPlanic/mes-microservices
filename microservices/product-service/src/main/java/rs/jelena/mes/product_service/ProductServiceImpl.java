package rs.jelena.mes.product_service;

import org.springframework.stereotype.Service;
import rs.jelena.mes.product_service.entity.ProductEntity;
import rs.jelena.mes.product_service.exception.ProductNotFoundException;
import rs.jelena.mes.product_service.messaging.ProductEventPublisher;
import rs.jelena.mes.product_service.model.Product;
import rs.jelena.mes.product_service.model.ProductRequest;
import rs.jelena.mes.product_service.repository.ProductRepository;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductEventPublisher eventPublisher;

    public ProductServiceImpl(ProductRepository productRepository, ProductEventPublisher eventPublisher) {
        this.productRepository = productRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Product getProduct(int productId) {
        return toProduct(findEntity(productId));
    }

    @Override
    public Product createProduct(ProductRequest request) {
        ProductEntity entity = new ProductEntity(request.name(), request.cycleTimeSeconds());
        ProductEntity saved = productRepository.save(entity); // INSERT
        eventPublisher.productCreated(saved);
        return toProduct(saved);
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::toProduct)
                .toList();
    }

    @Override
    public Product updateProduct(int productId, ProductRequest request) {
        ProductEntity entity = findEntity(productId);
        entity.update(request.name(), request.cycleTimeSeconds());
        //return toProduct(productRepository.save(entity));
        ProductEntity saved = productRepository.save(entity);
        eventPublisher.productUpdated(saved);
        return toProduct(saved);
    }

    @Override
    public void deleteProduct(int productId) {
        ProductEntity entity = findEntity(productId);
        productRepository.delete(entity);
        eventPublisher.productDeleted(entity);
    }

    private Product toProduct(ProductEntity entity){
        return new Product(entity.getId(), entity.getName(), entity.getCycleTimeSeconds());
    }

    private ProductEntity findEntity(int productId){
        return productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }
}
