package dao;

import database.DBConnection;
import model.DonHang;
import util.SessionManager;
import util.ValidationUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO phân hệ Quản lý Đơn hàng (tbl_DonHang).
 * JOIN đầy đủ Khách hàng, Phòng Concept, Gói chụp; kiểm tra trạng thái trước khi sửa/hủy.
 */
public class DonHangDAO {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public List<DonHang> getAll() {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT dh.MaDH, dh.MaKH, dh.MaPhong, dh.MaGoi, dh.NgayChup, " +
                         "       dh.TongTien, dh.TienCoc, dh.TrangThai, " +
                         "       kh.HoTen AS TenKH, pc.TenPhong, gc.TenGoi " +
                         "FROM tbl_DonHang dh " +
                         "INNER JOIN tbl_KhachHang kh    ON dh.MaKH    = kh.MaKH " +
                         "INNER JOIN tbl_PhongConcept pc ON dh.MaPhong = pc.MaPhong " +
                         "INNER JOIN tbl_GoiChup gc      ON dh.MaGoi   = gc.MaGoi " +
                         "ORDER BY dh.NgayChup DESC, dh.MaDH DESC";
            List<DonHang> list = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("NgayChup");
                    DonHang dh = new DonHang(
                        rs.getString("MaDH"),
                        rs.getString("MaKH"),
                        rs.getString("MaPhong"),
                        rs.getString("MaGoi"),
                        ts != null ? ts.toLocalDateTime() : LocalDateTime.now(),
                        rs.getLong("TongTien"),
                        rs.getLong("TienCoc"),
                        rs.getNString("TrangThai")
                    );
                    dh.setTenKhachHang(rs.getNString("TenKH"));
                    dh.setTenPhong(rs.getNString("TenPhong"));
                    dh.setTenGoi(rs.getNString("TenGoi"));
                    list.add(dh);
                }
                return list;
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            List<DonHang> res = new ArrayList<>();
            for (DonHang dh : DemoDataStore.DON_HANG) {
                dh.setTenKhachHang(DemoDataStore.findTenKhachHang(dh.getMaKH()));
                dh.setTenPhong(DemoDataStore.findTenPhong(dh.getMaPhong()));
                dh.setTenGoi(DemoDataStore.findTenGoi(dh.getMaGoi()));
                res.add(dh);
            }
            return res;
        }
    }

    public DonHang getById(String maDH) {
        return getAll().stream()
            .filter(d -> d.getMaDH().equalsIgnoreCase(maDH))
            .findFirst().orElse(null);
    }

    public void insert(DonHang dh) {
        validateDonHang(dh);
        String tt = ValidationUtil.isBlank(dh.getTrangThai()) ? "Chờ chụp" : dh.getTrangThai();
        if (!DBConnection.isDemoMode()) {
            String sql = "INSERT INTO tbl_DonHang (MaDH, MaKH, MaPhong, MaGoi, NgayChup, TongTien, TienCoc, TrangThai) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, dh.getMaDH().trim());
                ps.setString(2, dh.getMaKH().trim());
                ps.setString(3, dh.getMaPhong().trim());
                ps.setString(4, dh.getMaGoi().trim());
                ps.setTimestamp(5, Timestamp.valueOf(dh.getNgayChup()));
                ps.setLong(6, dh.getTongTien());
                ps.setLong(7, dh.getTienCoc());
                ps.setNString(8, tt);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Tạo đơn hàng", "Tạo đơn hàng " + dh.getMaDH());
                return;
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            boolean dup = DemoDataStore.DON_HANG.stream().anyMatch(x -> x.getMaDH().equalsIgnoreCase(dh.getMaDH().trim()));
            if (dup) {
                throw new IllegalStateException("Mã đơn hàng '" + dh.getMaDH() + "' đã tồn tại.");
            }
            dh.setTrangThai(tt);
            dh.setTenKhachHang(DemoDataStore.findTenKhachHang(dh.getMaKH()));
            dh.setTenPhong(DemoDataStore.findTenPhong(dh.getMaPhong()));
            dh.setTenGoi(DemoDataStore.findTenGoi(dh.getMaGoi()));
            DemoDataStore.DON_HANG.add(dh);
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Tạo đơn hàng", "Tạo đơn hàng " + dh.getMaDH());
    }

    /**
     * Luật nghiệp vụ bắt buộc: Chỉ cho phép sửa đơn hàng khi chưa ở trạng thái 'Đã hoàn tất'.
     */
    public void update(DonHang dh) {
        DonHang existing = getById(dh.getMaDH());
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy đơn hàng '" + dh.getMaDH() + "'.");
        }
        if ("Đã hoàn tất".equalsIgnoreCase(existing.getTrangThai())) {
            throw new IllegalStateException("Không thể sửa đơn hàng '" + dh.getMaDH() + "' vì đơn đã ở trạng thái 'Đã hoàn tất'.");
        }
        validateDonHang(dh);
        if (!DBConnection.isDemoMode()) {
            String sql = "UPDATE tbl_DonHang SET MaKH = ?, MaPhong = ?, MaGoi = ?, NgayChup = ?, " +
                         "TongTien = ?, TienCoc = ?, TrangThai = ? WHERE MaDH = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, dh.getMaKH().trim());
                ps.setString(2, dh.getMaPhong().trim());
                ps.setString(3, dh.getMaGoi().trim());
                ps.setTimestamp(4, Timestamp.valueOf(dh.getNgayChup()));
                ps.setLong(5, dh.getTongTien());
                ps.setLong(6, dh.getTienCoc());
                ps.setNString(7, dh.getTrangThai());
                ps.setString(8, dh.getMaDH().trim());
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Sửa đơn hàng", "Cập nhật đơn hàng " + dh.getMaDH());
                return;
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            for (DonHang x : DemoDataStore.DON_HANG) {
                if (x.getMaDH().equalsIgnoreCase(dh.getMaDH())) {
                    x.setMaKH(dh.getMaKH());
                    x.setMaPhong(dh.getMaPhong());
                    x.setMaGoi(dh.getMaGoi());
                    x.setNgayChup(dh.getNgayChup());
                    x.setTongTien(dh.getTongTien());
                    x.setTienCoc(dh.getTienCoc());
                    x.setTrangThai(dh.getTrangThai());
                    break;
                }
            }
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Sửa đơn hàng", "Cập nhật đơn hàng " + dh.getMaDH());
    }

    public String huyDonHang(String maDH) {
        return huyDonHang(maDH, "Hủy theo yêu cầu khách hàng");
    }

    /**
     * Luật nghiệp vụ bắt buộc (SD Hình 2.20):
     * - Chỉ cho phép hủy khi trạng thái là 'Chờ chụp' hoặc 'Đã đặt cọc' (chặn 'Đã hoàn tất' / 'Đang chụp').
     * - Bắt buộc nhập lý do hủy và lưu vết vào nhật ký hệ thống (tbl_AuditLog).
     */
    public String huyDonHang(String maDH, String lyDo) {
        if (ValidationUtil.isBlank(lyDo)) {
            throw new IllegalArgumentException("Vui lòng nhập lý do hủy đơn hàng.");
        }
        DonHang existing = getById(maDH);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy đơn hàng '" + maDH + "'.");
        }
        String tt = existing.getTrangThai();
        if ("Đã hoàn tất".equalsIgnoreCase(tt) || "Đang chụp".equalsIgnoreCase(tt)) {
            throw new IllegalStateException(
                "Không được phép hủy đơn hàng '" + maDH + "' đang ở trạng thái '" + tt + "'."
            );
        }
        if ("Đã hủy".equalsIgnoreCase(tt)) {
            throw new IllegalStateException("Đơn hàng '" + maDH + "' đã ở trạng thái 'Đã hủy'.");
        }

        String note = "Chuyển đơn hàng " + maDH + " -> Đã hủy (Lý do: " + lyDo.trim() + ")";
        if (!DBConnection.isDemoMode()) {
            String sql = "UPDATE tbl_DonHang SET TrangThai = N'Đã hủy' WHERE MaDH = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maDH);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Hủy đơn hàng", note);
                return "Đã hủy đơn hàng '" + maDH + "' thành công.";
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            for (DonHang x : DemoDataStore.DON_HANG) {
                if (x.getMaDH().equalsIgnoreCase(maDH)) {
                    x.setTrangThai("Đã hủy");
                    break;
                }
            }
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Hủy đơn hàng", note);
        return "Đã hủy đơn hàng '" + maDH + "' thành công.";
    }

    private void validateDonHang(DonHang dh) {
        if (ValidationUtil.isBlank(dh.getMaDH()) || ValidationUtil.isBlank(dh.getMaKH())
                || ValidationUtil.isBlank(dh.getMaPhong()) || ValidationUtil.isBlank(dh.getMaGoi())
                || dh.getNgayChup() == null) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ thông tin đơn hàng (Mã ĐH, Khách hàng, Phòng, Gói chụp, Ngày chụp).");
        }
        if (dh.getTongTien() <= 0) {
            throw new IllegalArgumentException("Tổng tiền đơn hàng phải lớn hơn 0.");
        }
        if (dh.getTienCoc() < 0 || dh.getTienCoc() > dh.getTongTien()) {
            throw new IllegalArgumentException("Tiền đặt cọc phải nằm trong khoảng từ 0 đến Tổng tiền đơn hàng.");
        }
    }
}
