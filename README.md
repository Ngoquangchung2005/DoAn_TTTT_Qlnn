# Hệ thống Quản lý Nhân sự Nội bộ - Internal HR Management Portal

Đây là dự án đồ án môn học xây dựng một cổng thông tin quản lý nhân sự cho doanh nghiệp vừa và nhỏ, sử dụng Spring Boot và Thymeleaf.

## ✨ Tính năng nổi bật

- **Phân quyền người dùng:** Admin & User.
- **Quản lý Nhân viên:** Thêm, sửa, xóa, xem danh sách nhân viên.
- **Quản lý Lương & Hợp đồng:** Tự động hóa tính lương, quản lý hợp đồng.
- **Dashboard trực quan:** Thống kê nhân sự, trạng thái yêu cầu bằng biểu đồ.
- **Tương tác nội bộ:** Chat nhóm, gửi và phê duyệt yêu cầu.
- **Tự động hóa:** Gửi email thông báo khi trạng thái yêu cầu thay đổi.
- **Bảo mật:** Ghi lại nhật ký hoạt động của người quản trị.

## 📸 Giao diện ứng dụng

**Trang Đăng nhập**
![login](https://github.com/user-attachments/assets/1fc14f79-9703-4642-bda1-6377fb29fb95)

**Dashboard của Admin**
![admin](https://github.com/user-attachments/assets/002abcd7-9eea-44ac-b00b-0e8532e4ad2f)

**Dashboard của User**
![user](https://github.com/user-attachments/assets/df046235-6dd8-46ee-8020-0bfeaa882533)

## 🚀 Hướng dẫn cài đặt và chạy thử

### Yêu cầu
- JDK 21 hoặc cao hơn.
- Maven 3.9+.
- MySQL Server.

### Các bước cài đặt

1.  **Clone repository về máy:**
    ```bash
    git clone [URL-repository-cua-ban]
    ```

2.  **Cài đặt Database:**
    - Mở công cụ quản lý MySQL (MySQL Workbench, HeidiSQL...).
    - Tạo một database mới với tên là `companydb`.
    - Import file `database/database.sql` vào database vừa tạo để có cấu trúc bảng và dữ liệu mẫu.

3.  **Cấu hình ứng dụng:**
    - Mở file `src/main/resources/application.properties`.
    - Cập nhật lại thông tin kết nối database nếu cần:
      ```properties
      spring.datasource.username=your_username
      spring.datasource.password=your_password
      ```

4.  **Chạy ứng dụng:**
    - Mở project bằng IntelliJ hoặc IDE khác.
    - Chạy file `InternalManagementApplication.java` hoặc dùng lệnh Maven:
      ```bash
      mvn spring-boot:run
      ```

5.  **Truy cập ứng dụng:**
    Mở trình duyệt và truy cập vào `http://localhost:8080`.

    - **Tài khoản Admin mẫu:**
      - **Employee ID:** `HMP8`
      - **Password:** `1234`
    - **Tài khoản User mẫu:**
      - **Employee ID:** `HMP11`
      - **Password:** `1234`

Chúc bạn thành công!
