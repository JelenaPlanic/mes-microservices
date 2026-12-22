package rs.jelena.mes.product_service.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import rs.jelena.mes.product_service.model.Product;
import rs.jelena.mes.product_service.model.ProductRequest;
import rs.jelena.mes.product_service.service.ProductService;


import java.net.URI;
import java.util.List;

@RestController
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService){
        this.productService = productService;
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable int id){
        return ResponseEntity.ok(productService.getProduct(id));
    }

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getAllProducts(){
        return  ResponseEntity.ok(productService.getAllProducts());
    }

    @PostMapping("/products")
    public  ResponseEntity<Product> createProduct(@Valid @RequestBody ProductRequest request){
        Product created = productService.createProduct(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.productId())
                .toUri();
        return  ResponseEntity.created(location).body(created);
    }

    @PutMapping("/products/{id}")
    public   ResponseEntity<Product> updateProduct(@PathVariable int id,@Valid @RequestBody ProductRequest request){
        return ResponseEntity.ok( productService.updateProduct(id, request));
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable int id){
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

}
