package rs.jelena.mes.product_service.service;

import org.springframework.stereotype.Service;
import rs.jelena.mes.product_service.model.Product;

@Service
public class ProductServiceImpl implements ProductService {

    @Override
    public Product getProduct(int productId){
        return new Product(productId, "Proizvod-" + productId, 30);
    }
}
