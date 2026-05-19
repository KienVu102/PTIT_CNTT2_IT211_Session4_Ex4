
# Bài tập: Cập nhật & Xóa Sản Phẩm — PUT và DELETE Đúng Cách

Checklist (những việc sẽ làm trong tài liệu này):

- [x] Đọc và làm rõ nghiệp vụ: PUT và DELETE theo đường dẫn có ID
- [x] Phân tích ít nhất hai lỗi của Junior dev
- [x] Đưa ví dụ triển khai `PUT /api/v1/products/{productId}` và `DELETE /api/v1/products/{productId}` trong `ProductController`

## 1. Bối cảnh & Nghiệp vụ

Hệ thống quản lý kho cần hỗ trợ hai hành động bổ sung cho sản phẩm:

- PUT /api/v1/products/{productId}: cập nhật toàn bộ thông tin một sản phẩm theo ID
- DELETE /api/v1/products/{productId}: xóa sản phẩm theo ID

Yêu cầu nghiệp vụ quan trọng:

- Nếu `productId` không tồn tại khi thực hiện PUT hoặc DELETE → trả về lỗi thích hợp (HTTP 404 + thông báo rõ ràng)
- Sau khi DELETE thành công → trả về một thông báo xác nhận (không trả về body rỗng)

## 2. Tình huống bẫy logic — đoạn mã của Junior dev

Junior dev viết:

```java
@PostMapping("/products/{productId}")
public Product updateProduct(@PathVariable String productId, @RequestBody Product p) { ... }
```

Hãy chỉ ra lỗi và giải thích.

### Lỗi 1: Dùng `POST` thay vì `PUT` (hoặc `PATCH`)

- Giải thích: `POST` thường dùng để tạo mới một tài nguyên trong một collection (ví dụ `POST /products`). Hành động cập nhật một tài nguyên đã biết ID phải dùng `PUT` (toàn bộ thay thế) hoặc `PATCH` (cập nhật từng phần).
- Hậu quả: Gây nhầm lẫn về tính idempotency và ngữ nghĩa hành động; làm khó cho frontend/khách hàng API.

### Lỗi 2: URL chứa `{productId}` nhưng dùng `POST`

- Giải thích: Một `POST` trỏ tới một collection (không kèm ID) khi tạo mới. Đường dẫn chứa ID cho biết thao tác trên một tài nguyên cụ thể — tương ứng với `GET/PUT/PATCH/DELETE`.
- Hậu quả: Việc để ID trong URL trong khi dùng `POST` khiến API không nhất quán về mặt ngữ nghĩa.

Tóm lại: Để cập nhật một product có ID, đúng là phải khai báo `@PutMapping("/products/{productId}")` (hoặc `@PatchMapping` tùy yêu cầu).

## 3. Triển khai đề xuất cho `ProductController`

Dưới đây là ví dụ minh họa (Spring Boot) cho hai endpoint yêu cầu. Mục đích là minh họa xử lý lỗi khi ID không tồn tại và trả về thông báo xác nhận cho DELETE.

Ví dụ sử dụng `ResponseEntity` và `ResponseStatusException` (cách đơn giản và rõ ràng):

```java
// PUT: cập nhật toàn bộ sản phẩm
@PutMapping("/api/v1/products/{productId}")
public ResponseEntity<Product> updateProduct(@PathVariable String productId,
											 @RequestBody Product p) {
	Optional<Product> existing = productRepository.findById(productId);
	if (!existing.isPresent()) {
		throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product with id '" + productId + "' not found");
	}
	// đảm bảo ID đúng
	p.setId(productId);
	Product saved = productRepository.save(p);
	return ResponseEntity.ok(saved);
}

// DELETE: xóa sản phẩm
@DeleteMapping("/api/v1/products/{productId}")
public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable String productId) {
	Optional<Product> existing = productRepository.findById(productId);
	if (!existing.isPresent()) {
		throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product with id '" + productId + "' not found");
	}
	productRepository.deleteById(productId);
	Map<String, String> resp = Collections.singletonMap("message", "Product with id '" + productId + "' deleted successfully");
	return ResponseEntity.ok(resp);
}
```

Ghi chú thực thi:

- `productRepository` là một `CrudRepository<Product, String>` hoặc tương đương.
- Có thể thay `ResponseStatusException` bằng return `ResponseEntity.status(HttpStatus.NOT_FOUND).body(...)` nếu muốn trả về body lỗi riêng.
- Sau DELETE, trả về HTTP 200 kèm JSON xác nhận (theo yêu cầu không trả về body rỗng). Nếu muốn dùng HTTP 204 (No Content) thì body phải để trống — không phù hợp với yêu cầu ở đây.

## 4. Gợi ý kiểm thử

- Trường hợp PUT tồn tại: gửi PUT `/api/v1/products/123` với body đầy đủ → nhận 200 OK và object đã cập nhật.
- Trường hợp PUT không tồn tại: gửi PUT `/api/v1/products/999` → nhận 404 Not Found và thông báo rõ ràng.
- Trường hợp DELETE tồn tại: gửi DELETE `/api/v1/products/123` → nhận 200 OK và JSON {"message": "...deleted successfully"}.
- Trường hợp DELETE không tồn tại: gửi DELETE `/api/v1/products/999` → nhận 404 Not Found.

---

Nếu bạn muốn, tôi có thể tiếp tục và cập nhật file `ProductController.java` trong dự án để áp dụng chính xác mã mẫu phía trên — hoặc tạo thêm unit/integration test cho các endpoint này. Bạn muốn tôi thực hiện phần nào tiếp theo?

