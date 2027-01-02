package rs.jelena.mes.machine_service.entity;

import jakarta.persistence.*;
import rs.jelena.mes.machine_service.model.MachineStatus;

@Entity
@Table(name = "machines")
public class MachineEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @org.hibernate.annotations.Nationalized
    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MachineStatus status;

    protected  MachineEntity(){}

    public  MachineEntity(String name){
        this.name = name;
        this.status = MachineStatus.AVAILABLE;
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public MachineStatus getStatus() { return status; }

    public void startWorking(){
        this.status = MachineStatus.RUNNING;
    }

    public void release(){
        this.status = MachineStatus.AVAILABLE;
    }
}
