package rs.jelena.mes.work_order_service.entity;

import org.junit.jupiter.api.Test;
import rs.jelena.mes.work_order_service.model.WorkOrderStatus;

import static org.junit.jupiter.api.Assertions.*;

class WorkOrderEntityTest {

    @Test
    void newOrderIsPlanned() {
        WorkOrderEntity order = new WorkOrderEntity(1, 100);

        assertEquals(WorkOrderStatus.PLANNED, order.getStatus());
    }

    @Test
    void plannedOrderCanBeStarted() {
        WorkOrderEntity order = new WorkOrderEntity(1, 100);   // pripremi

        order.start();                                         // uradi

        assertEquals(WorkOrderStatus.IN_PROGRESS, order.getStatus());   // proveri
    }

    @Test
    void startedOrderCannotBeStartedAgain() {
        WorkOrderEntity order = new WorkOrderEntity(1, 100);
        order.start();

        assertThrows(IllegalStateException.class, () -> order.start());   // očekujemo grešku
    }

    @Test
    void plannedOrderCannotBeCompleted() {
        WorkOrderEntity order = new WorkOrderEntity(1, 100);

        assertThrows(IllegalStateException.class, () -> order.complete());
    }

    // tvoj test: planiran nalog može da se otkaže
    @Test
    void plannedOrderCanBeCancelled() {
        WorkOrderEntity order = new WorkOrderEntity(1, 100);

        order.cancel();

        assertEquals(WorkOrderStatus.CANCELLED, order.getStatus());
    }

    // završen nalog ne može da se otkaže
    @Test
    void completedOrderCannotBeCancelled() {
        WorkOrderEntity order = new WorkOrderEntity(1, 100);
        order.start();
        order.complete();      // sada je COMPLETED

        assertThrows(IllegalStateException.class, () -> order.cancel());
    }

    // otkazan nalog ne može opet da se otkaže
    @Test
    void cancelledOrderCannotBeCancelledAgain() {
        WorkOrderEntity order = new WorkOrderEntity(1, 100);
        order.cancel();        // sada je CANCELLED

        assertThrows(IllegalStateException.class, () -> order.cancel());
    }
}
