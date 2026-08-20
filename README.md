# 🎟️ Concert Ticket Booking System

Hệ thống RESTful API & Admin Portal phục vụ Đặt vé Concert trực tuyến, tích hợp thanh toán Ví MoMo Sandbox, chống oversell vé nguyên tử (Atomic Anti-Oversell) và quản lý Voucher giảm giá.

---

## 🛠️ 1. Hướng dẫn thiết lập & Chạy ứng dụng ở môi trường cục bộ (Local)

### 📋 Yêu cầu tiên quyết
- **Java**: Version 21 trở lên
- **Maven**: 3.8+ (hoặc dùng `mvnw` đi kèm dự án)
- **Database**: MySQL 8.0+
- **Ngrok** (Dành cho MoMo Webhook IPN Callback)

### 🚀 Các bước khởi chạy

#### Bước 1: Khởi tạo Database MySQL
Tạo một schema database có tên `concert_db` trong MySQL:
```sql
CREATE DATABASE concert_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

#### Bước 2: Cấu hình `application.yaml`
Mở file `concert-ticket-booking/src/main/resources/application.yaml` và chỉnh sửa thông số kết nối MySQL của bạn:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/concert_db
    username: root
    password: YOUR_MYSQL_PASSWORD # Điền mật khẩu MySQL của bạn
```

#### Bước 3: Cấu hình Ngrok cho MoMo Callback (Tùy chọn)
Chạy ngrok expose cổng 8000 ra môi trường internet:
```bash
ngrok http 8000
```
Cập nhật domain ngrok nhận được vào `application.yaml`:
```yaml
momo:
  redirectUrl: https://YOUR_NGROK_DOMAIN/booking/admin/payments
  ipnUrl: https://YOUR_NGROK_DOMAIN/booking/payments/momo/callback
```

#### Bước 4: Chạy ứng dụng Spring Boot
Chạy lệnh Maven wrapper sau để khởi động server ở cổng `8000`:
```bash
cd concert-ticket-booking
./mvnw spring-boot:run
```
Sau khi ứng dụng khởi động thành công:
- **Tài khoản Admin mặc định**: `admin@domain.com` / `admin123` (Quyền OPS)
- **Tài khoản Customer mặc định**: `user@domain.com` / `user123` (Quyền CUSTOMER)

---

## 📖 2. Tài liệu API & Swagger UI

Ứng dụng tích hợp tự động **Swagger UI (OpenAPI 3.0)**. Khi ứng dụng đang chạy, truy cập vào đường dẫn sau trên trình duyệt:

👉 **[http://localhost:8000/booking/swagger-ui.html](http://localhost:8000/booking/swagger-ui.html)**

### Danh sách các API chính:
- **Authentication**: `POST /booking/auth/login`, `POST /booking/auth/token`, `POST /booking/auth/introspect`
- **Users**: `POST /booking/users`, `GET /booking/users/{userId}`
- **Concerts**: `GET /booking/concerts`, `GET /booking/concerts/{concertId}`, `POST /booking/concerts` (OPS)
- **Ticket Categories**: `GET /booking/ticket-categories/concert/{concertId}`, `POST /booking/ticket-categories` (OPS)
- **Vouchers**: `GET /booking/vouchers/code/{code}`, `POST /booking/vouchers` (OPS)
- **Bookings**: `POST /booking/bookings` (Đặt vé), `GET /booking/bookings/my`, `POST /booking/bookings/{id}/cancel`
- **Payments**: `POST /booking/payments/initiate` (Khởi tạo MoMo), `POST /booking/payments/momo/callback` (IPN Webhook)

---

## 🧪 3. Quy chuẩn Unit Test & Cách chạy

### 📐 Quy chuẩn viết Unit Test
- Sử dụng framework **JUnit 5 (Jupiter)** và **Mockito**.
- Các file test đặt trong thư mục `src/test/java/vn/geekup/concert_ticket_booking/...` tương ứng với package của Service.
- Sử dụng annotation `@ExtendWith(MockitoExtension.class)` cho test class.
- Áp dụng cấu trúc **AAA (Arrange - Act - Assert)** hoặc **Given - When - Then**.
- Phải cover đủ cả trường hợp **Thành công (Happy Path)** và các trường hợp **Ngoại lệ (Edge cases / AppException)**.

### 🏃 Cách chạy Unit Test
Chạy toàn bộ test suite của dự án bằng lệnh Maven:
```bash
cd concert-ticket-booking
./mvnw test
```
Chạy một class test cụ thể:
```bash
./mvnw test -Dtest=BookingServiceTest
```

---

## 📐 4. Hướng dẫn & Quy chuẩn viết mã (Code Conventions)

Khi phát triển thêm một Feature / REST API mới trong dự án, thành viên cần tuân thủ cấu trúc Package by Feature:

### Cấu trúc thư mục theo tính năng (Feature-based Package)
```text
vn.geekup.concert_ticket_booking.<feature_name>/
├── controller/        # REST Controllers & Admin Web Controllers
├── dto/
│   ├── request/       # Request DTOs (có Jakarta Validation)
│   └── response/      # Response DTOs
├── entity/            # JPA Entities (kế thừa BaseEntity)
├── enums/             # Enums liên quan đến feature
├── repository/        # Spring Data JPA Repositories
└── service/           # Service Interfaces / Implementations
```

### Các bước phát triển một API mới (Ví dụ: Feature `Feedback`):

1. **Tạo Entity**: Tạo class `Feedback.java` kế thừa `BaseEntity`.
2. **Tạo DTO**:
   - `FeedbackCreateRequest`: Khai báo validation (`@NotBlank`, `@NotNull`).
   - `FeedbackResponse`: Khai báo thông tin trả về người dùng.
3. **Tạo Repository**: Khai báo `FeedbackRepository` kế thừa `JpaRepository`.
4. **Tạo Service**: Viết class `FeedbackService`, tiêm dependencies bằng `@RequiredArgsConstructor` + `@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)`.
5. **Tạo Controller**: Viết `FeedbackController` trả về `ApiResponse<T>`.
6. **Viết Unit Test**: Tạo `FeedbackServiceTest` để test logic service trước khi commit code.
7. **Quy chuẩn Comment**: **100% Comment và Javadoc trong codebase sử dụng TIẾNG VIỆT**.
