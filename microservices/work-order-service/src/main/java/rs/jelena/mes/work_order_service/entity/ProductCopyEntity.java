package rs.jelena.mes.work_order_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name ="product_copies")
public class ProductCopyEntity {
    @Id
    private Integer productId;

    @org.hibernate.annotations.Nationalized
    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private int cycleTimeSeconds;

    @Column(nullable = false)
    private boolean active;

    protected ProductCopyEntity() {}

    public ProductCopyEntity(Integer productId, String name, int cycleTimeSeconds, boolean active) {
        this.productId = productId;
        this.name = name;
        this.cycleTimeSeconds = cycleTimeSeconds;
        this.active = active;
    }

    public Integer getProductId() { return productId; }
    public String getName() { return name; }
    public int getCycleTimeSeconds() { return cycleTimeSeconds; }
    public boolean isActive() { return active; }
}
