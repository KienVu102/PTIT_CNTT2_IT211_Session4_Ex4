package com.example.session4_ex4;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private static final List<Product> DATABASE = new ArrayList<>();
    static {
        DATABASE.add(new Product("P001", "Laptop Dell XPS", 1500.0, 10));
        DATABASE.add(new Product("P002", "iPhone 15 Pro", 1200.0, 25));
    }

    static class Product {
        private String productId;
        private String name;
        private double price;
        private int stock;

        public Product() {}
        public Product(String productId, String name, double price, int stock) {
            this.productId = productId;
            this.name = name;
            this.price = price;
            this.stock = stock;
        }

        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
        public int getStock() { return stock; }
        public void setStock(int stock) { this.stock = stock; }
    }


    @PutMapping("/{productId}")
    public ResponseEntity<?> updateProduct(
            @PathVariable String productId,
            @RequestBody Product updatedProduct) {

        Optional<Product> productOptional = DATABASE.stream()
                .filter(p -> p.getProductId().equalsIgnoreCase(productId))
                .findFirst();

        if (productOptional.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Lỗi: Không tìm thấy sản phẩm với ID: " + productId);
        }

        Product existingProduct = productOptional.get();
        existingProduct.setProductId(productId);
        existingProduct.setName(updatedProduct.getName());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setStock(updatedProduct.getStock());

        return ResponseEntity.ok(existingProduct);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<String> deleteProduct(@PathVariable String productId) {

        Optional<Product> productOptional = DATABASE.stream()
                .filter(p -> p.getProductId().equalsIgnoreCase(productId))
                .findFirst();

        if (productOptional.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Lỗi: Không thể xóa. Không tìm thấy sản phẩm với ID: " + productId);
        }

        DATABASE.remove(productOptional.get());

        return ResponseEntity.ok("Xác nhận: Đã xóa thành công sản phẩm có ID: " + productId);
    }
}
