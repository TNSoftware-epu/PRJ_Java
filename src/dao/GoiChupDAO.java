package dao;

import database.DBConnection;
import model.GoiChup;
import util.SessionManager;
import util.ValidationUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO phân hệ Quản lý Dịch vụ / Gói chụp (tbl_GoiChup).
 */
public class GoiChupDAO {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public List<GoiChup> getAll() {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT MaGoi, TenGoi, GiaGoi, SoAnhChinhSua, TrangThai FROM tbl_GoiChup ORDER BY MaGoi";
            List<GoiChup> list = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new GoiChup(
                        rs.getString("MaGoi"),
                        rs.getNString("TenGoi"),
                        rs.getLong("GiaGoi"),
                        rs.getInt("SoAnhChinhSua"),
                        rs.getNString("TrangThai")
                    ));
                }
                return list;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "tải danh sách gói chụp");
            }
        }
        synchronized (DemoDataStore.class) {
            return new ArrayList<>(DemoDataStore.GOI_CHUP);
        }
    }

    public boolean existsByTenGoi(String tenGoi, String excludeMaGoi) {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT COUNT(1) FROM tbl_GoiChup WHERE TenGoi = ? AND (? IS NULL OR MaGoi <> ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, tenGoi.trim());
                ps.setString(2, excludeMaGoi);
                ps.setString(3, excludeMaGoi);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "kiểm tra trùng tên gói chụp");
            }
        }
        synchronized (DemoDataStore.class) {
            return DemoDataStore.GOI_CHUP.stream().anyMatch(g ->
                g.getTenGoi().equalsIgnoreCase(tenGoi.trim())
                && (excludeMaGoi == null || !g.getMaGoi().equalsIgnoreCase(excludeMaGoi))
            );
        }
    }

    public boolean isUsedInOrders(String maGoi) {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT COUNT(1) FROM tbl_DonHang WHERE MaGoi = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maGoi);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "kiểm tra gói chụp trong đơn hàng");
            }
        }
        synchronized (DemoDataStore.class) {
            return DemoDataStore.DON_HANG.stream().anyMatch(dh -> dh.getMaGoi().equalsIgnoreCase(maGoi));
        }
    }

    public void insert(GoiChup goi) {
        SessionManager.requireRole("QL Studio");
        validateGoiChup(goi, null);
        String tt = ValidationUtil.isBlank(goi.getTrangThai()) ? "Đang kinh doanh" : goi.getTrangThai();
        if (!DBConnection.isDemoMode()) {
            String sql = "INSERT INTO tbl_GoiChup (MaGoi, TenGoi, GiaGoi, SoAnhChinhSua, TrangThai) VALUES (?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, goi.getMaGoi().trim());
                ps.setNString(2, goi.getTenGoi().trim());
                ps.setLong(3, goi.getGiaGoi());
                ps.setInt(4, goi.getSoAnhChinhSua());
                ps.setNString(5, tt);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Thêm gói chụp",
                    "Thêm gói " + goi.getMaGoi() + " - " + goi.getTenGoi());
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "thêm gói chụp");
            }
        }
        synchronized (DemoDataStore.class) {
            boolean dup = DemoDataStore.GOI_CHUP.stream().anyMatch(x -> x.getMaGoi().equalsIgnoreCase(goi.getMaGoi().trim()));
            if (dup) {
                throw new IllegalStateException("Mã gói chụp '" + goi.getMaGoi() + "' đã tồn tại.");
            }
            goi.setTrangThai(tt);
            DemoDataStore.GOI_CHUP.add(goi);
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Thêm gói chụp",
            "Thêm gói " + goi.getMaGoi() + " - " + goi.getTenGoi());
    }

    public void update(GoiChup goi) {
        SessionManager.requireRole("QL Studio");
        validateGoiChup(goi, goi.getMaGoi());
        if (!DBConnection.isDemoMode()) {
            String sql = "UPDATE tbl_GoiChup SET TenGoi = ?, GiaGoi = ?, SoAnhChinhSua = ?, TrangThai = ? WHERE MaGoi = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, goi.getTenGoi().trim());
                ps.setLong(2, goi.getGiaGoi());
                ps.setInt(3, goi.getSoAnhChinhSua());
                ps.setNString(4, goi.getTrangThai());
                ps.setString(5, goi.getMaGoi().trim());
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Cập nhật gói chụp",
                    "Cập nhật gói " + goi.getMaGoi() + " - " + goi.getTenGoi());
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "cập nhật gói chụp");
            }
        }
        synchronized (DemoDataStore.class) {
            for (GoiChup x : DemoDataStore.GOI_CHUP) {
                if (x.getMaGoi().equalsIgnoreCase(goi.getMaGoi())) {
                    x.setTenGoi(goi.getTenGoi().trim());
                    x.setGiaGoi(goi.getGiaGoi());
                    x.setSoAnhChinhSua(goi.getSoAnhChinhSua());
                    x.setTrangThai(goi.getTrangThai());
                    break;
                }
            }
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Cập nhật gói chụp",
            "Cập nhật gói " + goi.getMaGoi() + " - " + goi.getTenGoi());
    }

    public String xoaHoacNgungSuDung(String maGoi) {
        SessionManager.requireRole("QL Studio");
        boolean used = isUsedInOrders(maGoi);
        if (used) {
            if (!DBConnection.isDemoMode()) {
                String sql = "UPDATE tbl_GoiChup SET TrangThai = N'Ngừng sử dụng' WHERE MaGoi = ?";
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, maGoi);
                    ps.executeUpdate();
                    auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Ngừng sử dụng gói chụp",
                        "Gói " + maGoi + " đã có đơn hàng -> chuyển trạng thái Ngừng sử dụng");
                    return "Gói chụp '" + maGoi + "' đã được sử dụng trong đơn hàng nên hệ thống tự động chuyển sang trạng thái 'Ngừng sử dụng'.";
                } catch (SQLException ex) {
                    throw DBConnection.translateSqlException(ex, "ngừng sử dụng gói chụp");
                }
            }
            synchronized (DemoDataStore.class) {
                for (GoiChup g : DemoDataStore.GOI_CHUP) {
                    if (g.getMaGoi().equalsIgnoreCase(maGoi)) {
                        g.setTrangThai("Ngừng sử dụng");
                        break;
                    }
                }
            }
            auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Ngừng sử dụng gói chụp",
                "Gói " + maGoi + " đã có đơn hàng -> chuyển trạng thái Ngừng sử dụng");
            return "Gói chụp '" + maGoi + "' đã được sử dụng trong đơn hàng nên hệ thống tự động chuyển sang trạng thái 'Ngừng sử dụng'.";
        } else {
            if (!DBConnection.isDemoMode()) {
                String sql = "DELETE FROM tbl_GoiChup WHERE MaGoi = ?";
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, maGoi);
                    ps.executeUpdate();
                    auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Xóa gói chụp", "Xóa gói chưa sử dụng: " + maGoi);
                    return "Đã xóa gói chụp '" + maGoi + "' thành công.";
                } catch (SQLException ex) {
                    throw DBConnection.translateSqlException(ex, "xóa gói chụp");
                }
            }
            synchronized (DemoDataStore.class) {
                DemoDataStore.GOI_CHUP.removeIf(g -> g.getMaGoi().equalsIgnoreCase(maGoi));
            }
            auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Xóa gói chụp", "Xóa gói chưa sử dụng: " + maGoi);
            return "Đã xóa gói chụp '" + maGoi + "' thành công.";
        }
    }

    private void validateGoiChup(GoiChup goi, String excludeMaGoi) {
        if (ValidationUtil.isBlank(goi.getMaGoi()) || ValidationUtil.isBlank(goi.getTenGoi())) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ Mã gói và Tên gói chụp.");
        }
        if (goi.getGiaGoi() <= 0) {
            throw new IllegalArgumentException("Giá gói chụp phải lớn hơn 0.");
        }
        if (goi.getSoAnhChinhSua() < 0) {
            throw new IllegalArgumentException("Số ảnh chỉnh sửa không được âm.");
        }
        if (existsByTenGoi(goi.getTenGoi(), excludeMaGoi)) {
            throw new IllegalStateException("Tên gói chụp '" + goi.getTenGoi() + "' đã tồn tại.");
        }
    }
}
