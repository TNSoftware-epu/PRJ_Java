package dao;

import database.DBConnection;
import model.BienBan;
import util.SessionManager;
import util.ValidationUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO quản lý Biên bản sự vụ nhân viên (tbl_BienBan).
 */
public class BienBanDAO {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public List<BienBan> getAll() {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT bb.MaBienBan, bb.MaNV, nv.HoTen, bb.NoiDungSuVu, bb.ChiPhiBoiThuong, bb.NgayLap " +
                         "FROM tbl_BienBan bb " +
                         "INNER JOIN tbl_NhanVien nv ON bb.MaNV = nv.MaNV " +
                         "ORDER BY bb.NgayLap DESC, bb.MaBienBan DESC";
            List<BienBan> list = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date d = rs.getDate("NgayLap");
                    list.add(new BienBan(
                        rs.getString("MaBienBan"),
                        rs.getString("MaNV"),
                        rs.getNString("HoTen"),
                        rs.getNString("NoiDungSuVu"),
                        rs.getLong("ChiPhiBoiThuong"),
                        d != null ? d.toLocalDate() : LocalDate.now()
                    ));
                }
                return list;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "tải danh sách biên bản");
            }
        }
        synchronized (DemoDataStore.class) {
            List<BienBan> res = new ArrayList<>();
            for (BienBan bb : DemoDataStore.BIEN_BAN) {
                bb.setHoTenNV(DemoDataStore.findTenNhanVien(bb.getMaNV()));
                res.add(bb);
            }
            return res;
        }
    }

    public void insert(BienBan bb) {
        SessionManager.requireRole("QL Studio", "QL Thiết bị");
        if (ValidationUtil.isBlank(bb.getMaBienBan()) || ValidationUtil.isBlank(bb.getMaNV())
                || ValidationUtil.isBlank(bb.getNoiDungSuVu())) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ Mã biên bản, Nhân viên và Nội dung sự vụ.");
        }
        if (bb.getChiPhiBoiThuong() < 0) {
            throw new IllegalArgumentException("Chi phí bồi thường không được âm.");
        }
        LocalDate ngayLap = bb.getNgayLap() != null ? bb.getNgayLap() : LocalDate.now();
        if (!DBConnection.isDemoMode()) {
            String sql = "INSERT INTO tbl_BienBan (MaBienBan, MaNV, NoiDungSuVu, ChiPhiBoiThuong, NgayLap) VALUES (?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, bb.getMaBienBan().trim());
                ps.setString(2, bb.getMaNV().trim());
                ps.setNString(3, bb.getNoiDungSuVu().trim());
                ps.setLong(4, bb.getChiPhiBoiThuong());
                ps.setDate(5, Date.valueOf(ngayLap));
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Lập biên bản",
                    "Lập biên bản " + bb.getMaBienBan() + " cho NV " + bb.getMaNV());
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "lập biên bản");
            }
        }
        synchronized (DemoDataStore.class) {
            boolean dup = DemoDataStore.BIEN_BAN.stream().anyMatch(x -> x.getMaBienBan().equalsIgnoreCase(bb.getMaBienBan().trim()));
            if (dup) {
                throw new IllegalStateException("Mã biên bản '" + bb.getMaBienBan() + "' đã tồn tại.");
            }
            bb.setNgayLap(ngayLap);
            bb.setHoTenNV(DemoDataStore.findTenNhanVien(bb.getMaNV().trim()));
            DemoDataStore.BIEN_BAN.add(bb);
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Lập biên bản",
            "Lập biên bản " + bb.getMaBienBan() + " cho NV " + bb.getMaNV());
    }

    public void delete(String maBienBan) {
        SessionManager.requireRole("QL Studio");
        if (!DBConnection.isDemoMode()) {
            String sql = "DELETE FROM tbl_BienBan WHERE MaBienBan = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maBienBan);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Xóa biên bản", "Xóa biên bản " + maBienBan);
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "xóa biên bản");
            }
        }
        synchronized (DemoDataStore.class) {
            DemoDataStore.BIEN_BAN.removeIf(b -> b.getMaBienBan().equalsIgnoreCase(maBienBan));
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Xóa biên bản", "Xóa biên bản " + maBienBan);
    }
}
