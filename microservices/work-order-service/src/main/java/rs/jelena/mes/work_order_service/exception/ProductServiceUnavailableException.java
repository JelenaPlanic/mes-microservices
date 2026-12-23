package rs.jelena.mes.work_order_service.exception;

public class ProductServiceUnavailableException extends RuntimeException {
    public ProductServiceUnavailableException(Throwable cause) {
        super("Servis za proizvode trenutno nije dostupan, pokušajte kasnije", cause);
    }
}
