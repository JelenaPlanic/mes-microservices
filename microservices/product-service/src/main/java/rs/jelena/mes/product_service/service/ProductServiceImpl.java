package rs.jelena.mes.product_service.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import rs.jelena.mes.product_service.entity.ProductEntity;
import rs.jelena.mes.product_service.model.Product;
import rs.jelena.mes.product_service.repository.ProductRepository;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Product getProduct(int productId) {

        ProductEntity entity = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Proizvod " + productId + " ne postoji."
                ));

        return new Product(entity.getId(), entity.getName(), entity.getCycleTimeSeconds());
    }
}
