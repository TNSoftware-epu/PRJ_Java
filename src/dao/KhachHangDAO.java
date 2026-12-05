package dao;

import database.DBConnection;
import model.DonHang;
import model.KhachHang;
import util.SessionManager;
import util.ValidationUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO phân hệ Quản lý Khách hàng (tbl_KhachHang).
 * Truy vấn WHERE SDT trực tiếp (tận dụng IX_KhachHang_SDT), hỗ trợ Transaction tạo khách hàng kèm đơn hàng.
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
                throw DBConnection.translateSqlException(ex, "tải danh sách khách hàng");
            }
        }
        synchronized (DemoDataStore.class) {
            return new ArrayList<>(DemoDataStore.KHACH_HANG);
        }
    }

    /**
     * Truy vấn trực tiếp WHERE SDT = ? để tận dụng chỉ mục IX_KhachHang_SDT.
     */
    public KhachHang findBySdt(String sdt) {
        if (ValidationUtil.isBlank(sdt)) return null;
        String clean = sdt.trim();
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT MaKH, HoTen, SDT, Email, DiaChi FROM tbl_KhachHang WHERE SDT = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, clean);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new KhachHang(
                            rs.getString("MaKH"),
                            rs.getNString("HoTen"),
                            rs.getString("SDT"),
                            rs.getString("Email"),
                            rs.getNString("DiaChi")
                        );
                    }
                    return null;
                }
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "tra cứu khách hàng theo SĐT");
            }
        }
        synchronized (DemoDataStore.class) {
            return DemoDataStore.KHACH_HANG.stream()
                .filter(kh -> kh.getSdt().equals(clean))
                .findFirst().orElse(null);
        }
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
                throw DBConnection.translateSqlException(ex, "kiểm tra trùng SĐT khách hàng");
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
                throw DBConnection.translateSqlException(ex, "kiểm tra đơn hàng của khách hàng");
            }
        }
        synchronized (DemoDataStore.class) {
            return DemoDataStore.DON_HANG.stream().anyMatch(dh -> dh.getMaKH().equalsIgnoreCase(maKH));
        }
    }

    public void insert(KhachHang kh) {
        SessionManager.requireRole("QL Studio", "NV tư vấn");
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
                throw DBConnection.translateSqlException(ex, "thêm khách hàng");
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

    /**
     * Transaction gộp: Tạo mới (hoặc cập nhật) Khách hàng kèm tạo Đơn hàng trên cùng 1 kết nối, rollback nếu lỗi.
     */
    public void saveWithOrder(KhachHang kh, boolean isNewCustomer, DonHang dh) {
        SessionManager.requireRole("QL Studio", "NV tư vấn");
        validateKhachHang(kh, isNewCustomer ? null : kh.getMaKH());
        new DonHangDAO().validateDonHang(dh);
        String tt = dh.getTrangThai();

        if (!DBConnection.isDemoMode()) {
            try (Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    if (isNewCustomer) {
                        String sqlKH = "INSERT INTO tbl_KhachHang (MaKH, HoTen, SDT, Email, DiaChi) VALUES (?, ?, ?, ?, ?)";
                        try (PreparedStatement ps = conn.prepareStatement(sqlKH)) {
                            ps.setString(1, kh.getMaKH().trim());
                            ps.setNString(2, kh.getHoTen().trim());
                            ps.setString(3, kh.getSdt().trim());
                            ps.setString(4, kh.getEmail() != null ? kh.getEmail().trim() : null);
                            ps.setNString(5, kh.getDiaChi() != null ? kh.getDiaChi().trim() : null);
                            ps.executeUpdate();
                        }
                    } else {
                        String sqlKH = "UPDATE tbl_KhachHang SET HoTen = ?, SDT = ?, Email = ?, DiaChi = ? WHERE MaKH = ?";
                        try (PreparedStatement ps = conn.prepareStatement(sqlKH)) {
                            ps.setNString(1, kh.getHoTen().trim());
                            ps.setString(2, kh.getSdt().trim());
                            ps.setString(3, kh.getEmail() != null ? kh.getEmail().trim() : null);
                            ps.setNString(4, kh.getDiaChi() != null ? kh.getDiaChi().trim() : null);
                            ps.setString(5, kh.getMaKH().trim());
                            ps.executeUpdate();
                        }
                    }
                    String sqlDH = "INSERT INTO tbl_DonHang (MaDH, MaKH, MaPhong, MaGoi, NgayChup, TongTien, TienCoc, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sqlDH)) {
                        ps.setString(1, dh.getMaDH().trim());
                        ps.setString(2, kh.getMaKH().trim());
                        ps.setString(3, dh.getMaPhong().trim());
                        ps.setString(4, dh.getMaGoi().trim());
                        ps.setTimestamp(5, Timestamp.valueOf(dh.getNgayChup()));
                        ps.setLong(6, dh.getTongTien());
                        ps.setLong(7, dh.getTienCoc());
                        ps.setNString(8, tt);
                        ps.executeUpdate();
                    }
                    conn.commit();
                    auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Lưu KH kèm đơn hàng",
                        "KH " + kh.getMaKH() + " + Đơn hàng " + dh.getMaDH());
                    return;
                } catch (SQLException inner) {
                    conn.rollback();
                    throw inner;
                }
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "lưu khách hàng kèm đơn hàng");
            }
        }

        synchronized (DemoDataStore.class) {
            if (isNewCustomer) {
                boolean dupKH = DemoDataStore.KHACH_HANG.stream().anyMatch(x -> x.getMaKH().equalsIgnoreCase(kh.getMaKH().trim()));
                if (dupKH) throw new IllegalStateException("Mã khách hàng '" + kh.getMaKH() + "' đã tồn tại.");
            }
            boolean dupDH = DemoDataStore.DON_HANG.stream().anyMatch(x -> x.getMaDH().equalsIgnoreCase(dh.getMaDH().trim()));
            if (dupDH) throw new IllegalStateException("Mã đơn hàng '" + dh.getMaDH() + "' đã tồn tại.");

            if (isNewCustomer) {
                DemoDataStore.KHACH_HANG.add(kh);
            } else {
                for (KhachHang x : DemoDataStore.KHACH_HANG) {
                    if (x.getMaKH().equalsIgnoreCase(kh.getMaKH())) {
                        x.capNhatThongTin(kh.getHoTen().trim(), kh.getSdt().trim());
                        x.setEmail(kh.getEmail() != null ? kh.getEmail().trim() : "");
                        x.setDiaChi(kh.getDiaChi() != null ? kh.getDiaChi().trim() : "");
                        break;
                    }
                }
            }
            dh.setTenKhachHang(kh.getHoTen().trim());
            dh.setTenPhong(DemoDataStore.findTenPhong(dh.getMaPhong()));
            dh.setTenGoi(DemoDataStore.findTenGoi(dh.getMaGoi()));
            DemoDataStore.DON_HANG.add(dh);
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Lưu KH kèm đơn hàng",
            "KH " + kh.getMaKH() + " + Đơn hàng " + dh.getMaDH());
    }

    public void update(KhachHang kh) {
        SessionManager.requireRole("QL Studio", "NV tư vấn");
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
                throw DBConnection.translateSqlException(ex, "cập nhật khách hàng");
            }
        }
        synchronized (DemoDataStore.class) {
            for (KhachHang x : DemoDataStore.KHACH_HANG) {
                if (x.getMaKH().equalsIgnoreCase(kh.getMaKH())) {
                    x.capNhatThongTin(kh.getHoTen().trim(), kh.getSdt().trim());
                    x.setEmail(kh.getEmail() != null ? kh.getEmail().trim() : "");
                    x.setDiaChi(kh.getDiaChi() != null ? kh.getDiaChi().trim() : "");
                    break;
                }
            }
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Cập nhật khách hàng",
            "Cập nhật khách hàng " + kh.getMaKH() + " - " + kh.getHoTen());
    }

    public void delete(String maKH) {
        SessionManager.requireRole("QL Studio", "NV tư vấn");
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
                throw DBConnection.translateSqlException(ex, "xóa khách hàng");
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
