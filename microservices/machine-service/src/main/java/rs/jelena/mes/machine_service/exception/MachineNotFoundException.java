package rs.jelena.mes.machine_service.exception;

public class MachineNotFoundException  extends RuntimeException{
    public MachineNotFoundException(int machineId){
        super("Masina " + machineId + " ne postoji");
    }
}
