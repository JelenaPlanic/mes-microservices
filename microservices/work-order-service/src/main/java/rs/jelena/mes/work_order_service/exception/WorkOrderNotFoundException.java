package rs.jelena.mes.work_order_service.exception;

public class WorkOrderNotFoundException extends  RuntimeException{
    public WorkOrderNotFoundException(int workOrderId) {
        super("Radni nalog " + workOrderId + " ne postoji");
    }
}
