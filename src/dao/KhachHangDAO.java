package dao;

import database.DBConnection;
import model.KhachHang;
import util.SessionManager;
import util.ValidationUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO phân hệ Quản lý Khách hàng (tbl_KhachHang).
 * Kiểm tra định dạng SĐT Việt Nam, trùng SĐT và chặn xóa khi khách có đơn hàng.
 */
public class KhachHangDAO {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public List<KhachHang> getAll() {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT MaKH, HoTen, SDT, Email, DiaChi FROM tbl_KhachHang ORDER BY MaKH";
            List<KhachHang> list = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new KhachHang(
                        rs.getString("MaKH"),
                        rs.getNString("HoTen"),
                        rs.getString("SDT"),
                        rs.getString("Email"),
                        rs.getNString("DiaChi")
                    ));
                }
                return list;
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            return new ArrayList<>(DemoDataStore.KHACH_HANG);
        }
    }

    public KhachHang findBySdt(String sdt) {
        if (ValidationUtil.isBlank(sdt)) return null;
        String clean = sdt.trim();
        return getAll().stream()
            .filter(kh -> kh.getSdt().equals(clean))
            .findFirst().orElse(null);
    }

    public boolean existsBySdt(String sdt, String excludeMaKH) {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT COUNT(1) FROM tbl_KhachHang WHERE SDT = ? AND (? IS NULL OR MaKH <> ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, sdt.trim());
                ps.setString(2, excludeMaKH);
                ps.setString(3, excludeMaKH);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            return DemoDataStore.KHACH_HANG.stream().anyMatch(kh ->
                kh.getSdt().equals(sdt.trim()) && (excludeMaKH == null || !kh.getMaKH().equalsIgnoreCase(excludeMaKH))
            );
        }
    }

    public boolean hasOrders(String maKH) {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT COUNT(1) FROM tbl_DonHang WHERE MaKH = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maKH);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            return DemoDataStore.DON_HANG.stream().anyMatch(dh -> dh.getMaKH().equalsIgnoreCase(maKH));
        }
    }

    public void insert(KhachHang kh) {
        validateKhachHang(kh, null);
        if (!DBConnection.isDemoMode()) {
            String sql = "INSERT INTO tbl_KhachHang (MaKH, HoTen, SDT, Email, DiaChi) VALUES (?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, kh.getMaKH().trim());
                ps.setNString(2, kh.getHoTen().trim());
                ps.setString(3, kh.getSdt().trim());
                ps.setString(4, kh.getEmail() != null ? kh.getEmail().trim() : null);
                ps.setNString(5, kh.getDiaChi() != null ? kh.getDiaChi().trim() : null);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Thêm khách hàng",
                    "Thêm khách hàng " + kh.getMaKH() + " - " + kh.getHoTen());
                return;
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            boolean dup = DemoDataStore.KHACH_HANG.stream().anyMatch(x -> x.getMaKH().equalsIgnoreCase(kh.getMaKH().trim()));
            if (dup) {
                throw new IllegalStateException("Mã khách hàng '" + kh.getMaKH() + "' đã tồn tại.");
            }
            DemoDataStore.KHACH_HANG.add(kh);
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Thêm khách hàng",
            "Thêm khách hàng " + kh.getMaKH() + " - " + kh.getHoTen());
    }

    public void update(KhachHang kh) {
        validateKhachHang(kh, kh.getMaKH());
        if (!DBConnection.isDemoMode()) {
            String sql = "UPDATE tbl_KhachHang SET HoTen = ?, SDT = ?, Email = ?, DiaChi = ? WHERE MaKH = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, kh.getHoTen().trim());
                ps.setString(2, kh.getSdt().trim());
                ps.setString(3, kh.getEmail() != null ? kh.getEmail().trim() : null);
                ps.setNString(4, kh.getDiaChi() != null ? kh.getDiaChi().trim() : null);
                ps.setString(5, kh.getMaKH().trim());
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Cập nhật khách hàng",
                    "Cập nhật khách hàng " + kh.getMaKH() + " - " + kh.getHoTen());
                return;
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            for (KhachHang x : DemoDataStore.KHACH_HANG) {
                if (x.getMaKH().equalsIgnoreCase(kh.getMaKH())) {
                    x.setHoTen(kh.getHoTen().trim());
                    x.setSdt(kh.getSdt().trim());
                    x.setEmail(kh.getEmail() != null ? kh.getEmail().trim() : "");
                    x.setDiaChi(kh.getDiaChi() != null ? kh.getDiaChi().trim() : "");
                    break;
                }
            }
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Cập nhật khách hàng",
            "Cập nhật khách hàng " + kh.getMaKH() + " - " + kh.getHoTen());
    }

    /**
     * Luật nghiệp vụ bắt buộc: Chặn xóa nếu khách hàng đang có đơn hàng liên kết trong tbl_DonHang.
     */
    public void delete(String maKH) {
        if (hasOrders(maKH)) {
            throw new IllegalStateException(
                "Không thể xóa khách hàng '" + maKH + "' vì đang tồn tại đơn hàng liên kết trong hệ thống."
            );
        }
        if (!DBConnection.isDemoMode()) {
            String sql = "DELETE FROM tbl_KhachHang WHERE MaKH = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maKH);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Xóa khách hàng", "Xóa khách hàng " + maKH);
                return;
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            DemoDataStore.KHACH_HANG.removeIf(k -> k.getMaKH().equalsIgnoreCase(maKH));
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Xóa khách hàng", "Xóa khách hàng " + maKH);
    }

    private void validateKhachHang(KhachHang kh, String excludeMaKH) {
        if (ValidationUtil.isBlank(kh.getMaKH()) || ValidationUtil.isBlank(kh.getHoTen())) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ Mã khách hàng và Họ tên.");
        }
        if (!ValidationUtil.isValidVietnamPhone(kh.getSdt())) {
            throw new IllegalArgumentException("Số điện thoại không đúng định dạng Việt Nam (10 số, đầu 03/05/07/08/09 hoặc +84).");
        }
        if (!ValidationUtil.isValidEmailOrEmpty(kh.getEmail())) {
            throw new IllegalArgumentException("Địa chỉ Email không hợp lệ.");
        }
        if (existsBySdt(kh.getSdt(), excludeMaKH)) {
            throw new IllegalStateException("Số điện thoại '" + kh.getSdt() + "' đã thuộc về một khách hàng khác.");
        }
    }
}
