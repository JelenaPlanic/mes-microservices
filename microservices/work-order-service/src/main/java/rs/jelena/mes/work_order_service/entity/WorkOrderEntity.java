package rs.jelena.mes.work_order_service.entity;

import jakarta.persistence.*;
import rs.jelena.mes.work_order_service.model.WorkOrderStatus;

@Entity
@Table(name = "work_orders")
public class WorkOrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private int productId;

    @Column(nullable = false)
    private int quantity;

    @Column
    private Integer machineId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WorkOrderStatus status;

    protected WorkOrderEntity(){}

    public WorkOrderEntity(int productId, int quantity, Integer machineId){
        this.productId = productId;
        this.quantity = quantity;
        this.machineId = machineId;
        this.status = WorkOrderStatus.PLANNED;
    }

    public Integer getId() { return id; }
    public int getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public WorkOrderStatus getStatus() { return status; }
    public Integer getMachineId() { return machineId; }

    public void start(){
        if(status != WorkOrderStatus.PLANNED){
            throw new IllegalStateException("Samo planiran nalog moze da se pokrene");
        }
        this.status = WorkOrderStatus.IN_PROGRESS;
    }

    public void complete(){
        if(status != WorkOrderStatus.IN_PROGRESS){
            throw new IllegalStateException("Samo nalog u toku moze da se zavrsi");
        }
        this.status = WorkOrderStatus.COMPLETED;
    }

    public void cancel() {
        if (status == WorkOrderStatus.COMPLETED || status == WorkOrderStatus.CANCELLED) {
            throw new IllegalStateException("Završen ili otkazan nalog ne može da se otkaže");
        }
        this.status = WorkOrderStatus.CANCELLED;
    }
}
