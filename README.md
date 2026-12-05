# Hệ thống Quản lý Studio Chụp ảnh — Aura Media Studio

Ứng dụng Desktop **Java Swing + Microsoft SQL Server 2022 (JDBC)** theo kiến trúc 3 tầng (`model` – `dao` – `ui`), tích hợp phân quyền theo vai trò (**RBAC**) và chế độ **Demo Fallback** (dữ liệu mẫu trên bộ nhớ khi chưa bật SQL Server).

## 06 Phân hệ nghiệp vụ chính (khớp 100% Báo cáo chốt & ERD 8 bảng)
1. **Quản lý Tài khoản nhân viên:** Xem danh sách, tạo/cập nhật/khóa tài khoản, phân quyền RBAC, đặt lại mật khẩu (SHA-256 + kiểm tra độ mạnh), Nhật ký hoạt động (Audit Log).
2. **Quản lý Nhân viên:** CRUD nhân viên (tùy chọn tạo kèm tài khoản, xóa yêu cầu xác thực lại mật khẩu `QL Studio`), biên bản sự vụ, thống kê nhân sự & xuất CSV (UTF-8 BOM).
3. **Quản lý Khách hàng:** CRUD, xem chi tiết, tìm kiếm realtime, kiểm tra SĐT + tùy chọn tạo kèm đơn hàng ngay, chặn xóa nếu đang có đơn hàng.
4. **Quản lý Đơn hàng:** Hiển thị JOIN đầy đủ, xem chi tiết, sửa đơn (chặn nếu `Đã hoàn tất`) và hủy đơn bắt buộc nhập lý do.
5. **Quản lý Lịch làm:** Lọc theo nhân viên/ngày, kiểm tra trùng ca, xóa yêu cầu xác thực mật khẩu `QL Studio`, duyệt yêu cầu đổi ca.
6. **Quản lý Dịch vụ (Gói chụp):** CRUD, xem chi tiết, tự động chuyển `Ngừng sử dụng` thay vì xóa cứng nếu gói đã có đơn hàng.

## Hướng dẫn chạy nhanh
- **Chạy bằng Maven** (tự tải `mssql-jdbc` và `flatlaf`):
  ```bash
  mvn clean compile exec:java
  ```
- **Chạy trực tiếp trên Windows** (chỉ cần JDK 17+):
  ```bat
  run.bat
  ```
- **Khởi tạo CSDL SQL Server 2022:** chạy file `QuanLyStudio.sql` trong SSMS.
- **Tài khoản mẫu:** `ql_studio` / `tv_minhanh` / `photo_duy` / `kt_linh` — Mật khẩu: `Studio@123`.
