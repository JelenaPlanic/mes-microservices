package rs.jelena.mes.machine_service.entity;

import org.junit.jupiter.api.Test;
import rs.jelena.mes.machine_service.model.MachineStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MachineEntityTest {

    @Test
    void newMachineIsAvailable() {
        MachineEntity machine = new MachineEntity("CNC 1");

        assertEquals(MachineStatus.AVAILABLE, machine.getStatus());
    }

    @Test
    void machineIsRunningAfterStart() {
        MachineEntity machine = new MachineEntity("CNC 1");   // pripremi

        machine.startWorking();                               // uradi

        assertEquals(MachineStatus.RUNNING, machine.getStatus());   // proveri
    }

    @Test
    void releasedMachineIsAvailableAgain() {
        MachineEntity machine = new MachineEntity("CNC 1");
        machine.startWorking();

        machine.release();

        assertEquals(MachineStatus.AVAILABLE, machine.getStatus());
    }
}
