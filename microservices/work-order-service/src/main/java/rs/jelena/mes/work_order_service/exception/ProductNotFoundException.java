package rs.jelena.mes.work_order_service.exception;

public class ProductNotFoundException extends  RuntimeException{
    public ProductNotFoundException(int productId){
        super("Proizvod " + productId + " ne postoji");
    }
}
