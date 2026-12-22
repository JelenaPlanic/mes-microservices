package rs.jelena.mes.product_service.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @org.hibernate.annotations.Nationalized
    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private int cycleTimeSeconds;

    protected ProductEntity(){}

    public ProductEntity(String name, int cycleTimeSeconds){
        this.name = name;
        this.cycleTimeSeconds = cycleTimeSeconds;
    }

    public Integer getId(){return id;}
    public String getName(){return name;}
    public int getCycleTimeSeconds() { return cycleTimeSeconds; }

    public void update(String name, int cycleTimeSeconds){
        this.name = name;
        this.cycleTimeSeconds = cycleTimeSeconds;
    }
}



