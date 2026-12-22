package rs.jelena.mes.product_service.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import rs.jelena.mes.product_service.entity.ProductEntity;
import rs.jelena.mes.product_service.model.Product;
import rs.jelena.mes.product_service.model.ProductRequest;
import rs.jelena.mes.product_service.repository.ProductRepository;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Product getProduct(int productId) {
        return toProduct(findEntity(productId));
    }

    @Override
    public Product createProduct(ProductRequest request) {
        ProductEntity entity = new ProductEntity(request.name(), request.cycleTimeSeconds());
        ProductEntity saved = productRepository.save(entity); // INSERT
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
        return toProduct(productRepository.save(entity));
    }

    @Override
    public void deleteProduct(int productId) {
        productRepository.delete(findEntity(productId));
    }

    private Product toProduct(ProductEntity entity){
        return new Product(entity.getId(), entity.getName(), entity.getCycleTimeSeconds());
    }

    private ProductEntity findEntity(int productId){
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Proizvod " + productId + " ne postoji."
                ));
    }
}
