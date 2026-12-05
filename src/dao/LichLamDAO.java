package dao;

import database.DBConnection;
import model.LichLam;
import util.SessionManager;
import util.ValidationUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO phân hệ Quản lý Lịch làm (tbl_LichLam).
 */
public class LichLamDAO {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public List<LichLam> getAll() {
        return filter(null, null);
    }

    public List<LichLam> filter(String maNV, LocalDate ngayLam) {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT ll.MaLich, ll.MaNV, nv.HoTen, ll.MaDH, ll.NgayLam, ll.CaLam, ll.TrangThaiDoiCa " +
                         "FROM tbl_LichLam ll " +
                         "INNER JOIN tbl_NhanVien nv ON ll.MaNV = nv.MaNV " +
                         "WHERE (? IS NULL OR ll.MaNV = ?) AND (? IS NULL OR ll.NgayLam = ?) " +
                         "ORDER BY ll.NgayLam DESC, ll.CaLam";
            List<LichLam> list = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maNV);
                ps.setString(2, maNV);
                if (ngayLam != null) {
                    Date d = Date.valueOf(ngayLam);
                    ps.setDate(3, d);
                    ps.setDate(4, d);
                } else {
                    ps.setNull(3, Types.DATE);
                    ps.setNull(4, Types.DATE);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Date d = rs.getDate("NgayLam");
                        list.add(new LichLam(
                            rs.getString("MaLich"),
                            rs.getString("MaNV"),
                            rs.getNString("HoTen"),
                            rs.getString("MaDH"),
                            d != null ? d.toLocalDate() : LocalDate.now(),
                            rs.getNString("CaLam"),
                            rs.getNString("TrangThaiDoiCa")
                        ));
                    }
                }
                return list;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "lọc lịch làm việc");
            }
        }
        synchronized (DemoDataStore.class) {
            List<LichLam> res = new ArrayList<>();
            for (LichLam ll : DemoDataStore.LICH_LAM) {
                boolean matchNV = (maNV == null || ll.getMaNV().equalsIgnoreCase(maNV));
                boolean matchDate = (ngayLam == null || ngayLam.equals(ll.getNgayLam()));
                if (matchNV && matchDate) {
                    ll.setHoTenNV(DemoDataStore.findTenNhanVien(ll.getMaNV()));
                    res.add(ll);
                }
            }
            return res;
        }
    }

    public boolean isTrungCa(String maNV, LocalDate ngayLam, String caLam, String excludeMaLich) {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT COUNT(1) FROM tbl_LichLam " +
                         "WHERE MaNV = ? AND NgayLam = ? AND CaLam = ? AND (? IS NULL OR MaLich <> ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maNV.trim());
                ps.setDate(2, Date.valueOf(ngayLam));
                ps.setNString(3, caLam.trim());
                ps.setString(4, excludeMaLich);
                ps.setString(5, excludeMaLich);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "kiểm tra trùng ca làm");
            }
        }
        synchronized (DemoDataStore.class) {
            return DemoDataStore.LICH_LAM.stream().anyMatch(ll ->
                ll.getMaNV().equalsIgnoreCase(maNV.trim())
                && ngayLam.equals(ll.getNgayLam())
                && ll.getCaLam().equalsIgnoreCase(caLam.trim())
                && (excludeMaLich == null || !ll.getMaLich().equalsIgnoreCase(excludeMaLich))
            );
        }
    }

    public void insert(LichLam ll) {
        SessionManager.requireRole("QL Studio", "NV tư vấn");
        validateLichLam(ll, null);
        String doiCa = ValidationUtil.isBlank(ll.getTrangThaiDoiCa()) ? "Không" : ll.getTrangThaiDoiCa();
        if (!DBConnection.isDemoMode()) {
            String sql = "INSERT INTO tbl_LichLam (MaLich, MaNV, MaDH, NgayLam, CaLam, TrangThaiDoiCa) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, ll.getMaLich().trim());
                ps.setString(2, ll.getMaNV().trim());
                ps.setString(3, ll.getMaDH().trim());
                ps.setDate(4, Date.valueOf(ll.getNgayLam()));
                ps.setNString(5, ll.getCaLam().trim());
                ps.setNString(6, doiCa);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Thêm lịch làm",
                    "Phân công " + ll.getMaNV() + " ngày " + ll.getNgayLam() + " (" + ll.getCaLam() + ")");
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "thêm lịch làm");
            }
        }
        synchronized (DemoDataStore.class) {
            boolean dup = DemoDataStore.LICH_LAM.stream().anyMatch(x -> x.getMaLich().equalsIgnoreCase(ll.getMaLich().trim()));
            if (dup) {
                throw new IllegalStateException("Mã lịch làm '" + ll.getMaLich() + "' đã tồn tại.");
            }
            ll.setTrangThaiDoiCa(doiCa);
            ll.setHoTenNV(DemoDataStore.findTenNhanVien(ll.getMaNV().trim()));
            DemoDataStore.LICH_LAM.add(ll);
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Thêm lịch làm",
            "Phân công " + ll.getMaNV() + " ngày " + ll.getNgayLam() + " (" + ll.getCaLam() + ")");
    }

    public void update(LichLam ll) {
        SessionManager.requireRole("QL Studio", "NV tư vấn");
        validateLichLam(ll, ll.getMaLich());
        if (!DBConnection.isDemoMode()) {
            String sql = "UPDATE tbl_LichLam SET MaNV = ?, MaDH = ?, NgayLam = ?, CaLam = ?, TrangThaiDoiCa = ? WHERE MaLich = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, ll.getMaNV().trim());
                ps.setString(2, ll.getMaDH().trim());
                ps.setDate(3, Date.valueOf(ll.getNgayLam()));
                ps.setNString(4, ll.getCaLam().trim());
                ps.setNString(5, ll.getTrangThaiDoiCa());
                ps.setString(6, ll.getMaLich().trim());
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Sửa lịch làm", "Cập nhật lịch " + ll.getMaLich());
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "cập nhật lịch làm");
            }
        }
        synchronized (DemoDataStore.class) {
            for (LichLam x : DemoDataStore.LICH_LAM) {
                if (x.getMaLich().equalsIgnoreCase(ll.getMaLich())) {
                    x.setMaNV(ll.getMaNV().trim());
                    x.setHoTenNV(DemoDataStore.findTenNhanVien(ll.getMaNV().trim()));
                    x.setMaDH(ll.getMaDH().trim());
                    x.setNgayLam(ll.getNgayLam());
                    x.setCaLam(ll.getCaLam().trim());
                    x.setTrangThaiDoiCa(ll.getTrangThaiDoiCa());
                    break;
                }
            }
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Sửa lịch làm", "Cập nhật lịch " + ll.getMaLich());
    }

    public void delete(String maLich) {
        SessionManager.requireRole("QL Studio");
        if (!DBConnection.isDemoMode()) {
            String sql = "DELETE FROM tbl_LichLam WHERE MaLich = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maLich);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Xóa lịch làm", "Xóa lịch làm " + maLich);
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "xóa lịch làm");
            }
        }
        synchronized (DemoDataStore.class) {
            DemoDataStore.LICH_LAM.removeIf(l -> l.getMaLich().equalsIgnoreCase(maLich));
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Xóa lịch làm", "Xóa lịch làm " + maLich);
    }

    public void duyetDoiCa(String maLich, String trangThaiMoi) {
        SessionManager.requireRole("QL Studio");
        if (!"Đã duyệt".equals(trangThaiMoi) && !"Từ chối".equals(trangThaiMoi)) {
            throw new IllegalArgumentException("Trạng thái duyệt đổi ca phải là 'Đã duyệt' hoặc 'Từ chối'.");
        }
        if (!DBConnection.isDemoMode()) {
            String sql = "UPDATE tbl_LichLam SET TrangThaiDoiCa = ? WHERE MaLich = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, trangThaiMoi);
                ps.setString(2, maLich);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Duyệt đổi ca",
                    "Lịch " + maLich + " -> " + trangThaiMoi);
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "duyệt đổi ca");
            }
        }
        synchronized (DemoDataStore.class) {
            for (LichLam x : DemoDataStore.LICH_LAM) {
                if (x.getMaLich().equalsIgnoreCase(maLich)) {
                    x.setTrangThaiDoiCa(trangThaiMoi);
                    break;
                }
            }
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Duyệt đổi ca",
            "Lịch " + maLich + " -> " + trangThaiMoi);
    }

    private void validateLichLam(LichLam ll, String excludeMaLich) {
        if (ValidationUtil.isBlank(ll.getMaLich()) || ValidationUtil.isBlank(ll.getMaNV())
                || ValidationUtil.isBlank(ll.getMaDH()) || ll.getNgayLam() == null
                || ValidationUtil.isBlank(ll.getCaLam())) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ Mã lịch, Nhân viên, Đơn hàng, Ngày làm và Ca làm.");
        }
        if (isTrungCa(ll.getMaNV(), ll.getNgayLam(), ll.getCaLam(), excludeMaLich)) {
            throw new IllegalStateException(
                "Nhân viên '" + ll.getMaNV() + "' đã có lịch làm vào ngày " + ll.getNgayLam() + " (" + ll.getCaLam() + "). Không thể xếp trùng ca!"
            );
        }
    }
}
