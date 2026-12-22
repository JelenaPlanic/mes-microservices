package rs.jelena.mes.product_service.service;

import rs.jelena.mes.product_service.model.Product;
import rs.jelena.mes.product_service.model.ProductRequest;

import java.util.List;

public interface ProductService {
    Product getProduct(int productId);
    Product createProduct(ProductRequest request);
    List<Product> getAllProducts();
    Product updateProduct(int productId, ProductRequest request);
    void deleteProduct(int productId);
}
