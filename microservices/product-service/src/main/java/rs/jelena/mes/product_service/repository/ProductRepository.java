package rs.jelena.mes.product_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.jelena.mes.product_service.entity.ProductEntity;

public interface ProductRepository  extends JpaRepository<ProductEntity,Integer> {
}
