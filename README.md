# Hệ thống Quản lý Studio Chụp ảnh — Aura Media Studio

Ứng dụng Desktop **Java Swing (JDK 17) + Microsoft SQL Server 2022 (JDBC)** theo kiến trúc phân tầng (`database` – `model` – `dao` – `ui` – `util`), tích hợp phân quyền theo vai trò (**RBAC** ở cả giao diện lẫn DAO), băm mật khẩu **PBKDF2WithHmacSHA256 + salt ngẫu nhiên**, Transaction đa bảng và chế độ **Demo** (bật chủ động tại màn hình Đăng nhập).

## 06 Phân hệ nghiệp vụ chính (khớp 100% Báo cáo chốt & ERD 9 bảng)
1. **Quản lý Tài khoản nhân viên:** Xem danh sách, tạo/cập nhật/khóa tài khoản, phân quyền RBAC, đặt lại mật khẩu (`PBKDF2WithHmacSHA256` + kiểm tra độ mạnh), Nhật ký hoạt động (`tbl_AuditLog`).
2. **Quản lý Nhân viên:** CRUD nhân viên (kế thừa `Nguoi`, kiểm tra trùng CCCD 12 số & SĐT, Transaction tạo kèm tài khoản, xóa yêu cầu xác thực mật khẩu `QL Studio`), biên bản sự vụ, thống kê nhân sự & xuất CSV (UTF-8 BOM).
3. **Quản lý Khách hàng:** CRUD (kế thừa `Nguoi`), xem chi tiết, tìm kiếm `WHERE SDT = ?` (chỉ mục `IX_KhachHang_SDT`), Transaction tạo khách hàng kèm đơn hàng, chặn xóa nếu đang có đơn hàng.
4. **Quản lý Đơn hàng:** Hiển thị JOIN đầy đủ, quản lý trạng thái bằng `enum TrangThaiDonHang`, quy tắc đặt cọc tối thiểu ≥ 30% (`TC07`), chặn sửa/hủy khi `Đã hoàn tất` và hủy đơn bắt buộc nhập lý do.
5. **Quản lý Lịch làm:** Lọc theo nhân viên/ngày, kiểm tra trùng ca, xóa yêu cầu xác thực mật khẩu `QL Studio`, duyệt yêu cầu đổi ca.
6. **Quản lý Dịch vụ (Gói chụp):** CRUD, xem chi tiết, tự động chuyển `Ngừng sử dụng` thay vì xóa cứng nếu gói đã có đơn hàng.

## Hướng dẫn cấu hình & chạy
1. **Khởi tạo CSDL SQL Server 2022:** mở SSMS chạy file `QuanLyStudio.sql` (hoặc `sqlcmd -S "localhost,1433" -U sa -P <mat_khau> -i QuanLyStudio.sql -f 65001`).
2. **Cấu hình kết nối CSDL:** sao chép `config/db.properties.example` thành `config/db.properties` và điền mật khẩu SQL Server của máy bạn *(hoặc cấu hình trực tiếp bằng nút **Cấu hình DB** trên màn hình Đăng nhập)*.
3. **Chạy bằng Maven / NetBeans (khuyến nghị — tự tải `mssql-jdbc` và `flatlaf`):**
   ```bash
   mvn clean compile exec:java
   ```
   *(Hoặc mở thư mục dự án trong Apache NetBeans và nhấn `F6`)*
4. **Chạy bằng `run.bat` (không dùng Maven):** cần chép sẵn 2 file `mssql-jdbc-*.jar` và `flatlaf-*.jar` vào thư mục `lib/` trước khi chạy `run.bat`.
5. **Tài khoản mẫu:** `ql_studio` / `tv_minhanh` / `photo_duy` / `kt_linh` — Mật khẩu: `Studio@123`.
