package rs.jelena.mes.product_service.exception;

public class ProductNotFoundException extends RuntimeException{

    public ProductNotFoundException(int productId){
        super("Proizvod " + productId + " ne postoji");
    }
}
