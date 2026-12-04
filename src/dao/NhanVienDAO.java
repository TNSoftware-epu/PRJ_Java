package dao;

import database.DBConnection;
import model.NhanVien;
import util.SessionManager;
import util.ValidationUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO phân hệ Quản lý Nhân viên (tbl_NhanVien): CRUD, chấm công và thống kê.
 */
public class NhanVienDAO {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public List<NhanVien> getAll() {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT MaNV, HoTen, ChucVu, SDT, NgayCong, TrangThai FROM tbl_NhanVien ORDER BY MaNV";
            List<NhanVien> list = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new NhanVien(
                        rs.getString("MaNV"),
                        rs.getNString("HoTen"),
                        rs.getNString("ChucVu"),
                        rs.getString("SDT"),
                        rs.getInt("NgayCong"),
                        rs.getNString("TrangThai")
                    ));
                }
                return list;
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            return new ArrayList<>(DemoDataStore.NHAN_VIEN);
        }
    }

    public boolean existsBySdt(String sdt, String excludeMaNV) {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT COUNT(1) FROM tbl_NhanVien WHERE SDT = ? AND (? IS NULL OR MaNV <> ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, sdt.trim());
                ps.setString(2, excludeMaNV);
                ps.setString(3, excludeMaNV);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            return DemoDataStore.NHAN_VIEN.stream().anyMatch(nv ->
                nv.getSdt().equals(sdt.trim()) && (excludeMaNV == null || !nv.getMaNV().equalsIgnoreCase(excludeMaNV))
            );
        }
    }

    public void insert(NhanVien nv) {
        validateNhanVien(nv, null);
        if (!DBConnection.isDemoMode()) {
            String sql = "INSERT INTO tbl_NhanVien (MaNV, HoTen, ChucVu, SDT, NgayCong, TrangThai) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nv.getMaNV().trim());
                ps.setNString(2, nv.getHoTen().trim());
                ps.setNString(3, nv.getChucVu().trim());
                ps.setString(4, nv.getSdt().trim());
                ps.setInt(5, nv.getNgayCong());
                ps.setNString(6, nv.getTrangThai());
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Thêm nhân viên",
                    "Thêm nhân viên " + nv.getMaNV() + " - " + nv.getHoTen());
                return;
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            boolean dup = DemoDataStore.NHAN_VIEN.stream().anyMatch(x -> x.getMaNV().equalsIgnoreCase(nv.getMaNV().trim()));
            if (dup) {
                throw new IllegalStateException("Mã nhân viên '" + nv.getMaNV() + "' đã tồn tại.");
            }
            DemoDataStore.NHAN_VIEN.add(nv);
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Thêm nhân viên",
            "Thêm nhân viên " + nv.getMaNV() + " - " + nv.getHoTen());
    }

    public void update(NhanVien nv) {
        validateNhanVien(nv, nv.getMaNV());
        if (!DBConnection.isDemoMode()) {
            String sql = "UPDATE tbl_NhanVien SET HoTen = ?, ChucVu = ?, SDT = ?, NgayCong = ?, TrangThai = ? WHERE MaNV = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, nv.getHoTen().trim());
                ps.setNString(2, nv.getChucVu().trim());
                ps.setString(3, nv.getSdt().trim());
                ps.setInt(4, nv.getNgayCong());
                ps.setNString(5, nv.getTrangThai());
                ps.setString(6, nv.getMaNV().trim());
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Cập nhật nhân viên",
                    "Cập nhật nhân viên " + nv.getMaNV() + " - " + nv.getHoTen());
                return;
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            for (NhanVien x : DemoDataStore.NHAN_VIEN) {
                if (x.getMaNV().equalsIgnoreCase(nv.getMaNV())) {
                    x.setHoTen(nv.getHoTen().trim());
                    x.setChucVu(nv.getChucVu().trim());
                    x.setSdt(nv.getSdt().trim());
                    x.setNgayCong(nv.getNgayCong());
                    x.setTrangThai(nv.getTrangThai());
                    break;
                }
            }
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Cập nhật nhân viên",
            "Cập nhật nhân viên " + nv.getMaNV() + " - " + nv.getHoTen());
    }

    /**
     * Xóa nhân viên (chặn xóa nếu đang có lịch làm việc liên kết; xóa kèm tài khoản/biên bản/nghỉ phép liên quan).
     */
    public void delete(String maNV) {
        if (SessionManager.getCurrentUser() != null
                && SessionManager.getCurrentUser().getMaNV().equalsIgnoreCase(maNV)) {
            throw new IllegalStateException("Không thể xóa hồ sơ của nhân viên đang đăng nhập.");
        }
        if (hasRelatedSchedule(maNV)) {
            throw new IllegalStateException("Nhân viên '" + maNV + "' đang được phân công trong Lịch làm việc. Vui lòng xóa lịch làm trước hoặc chuyển trạng thái sang 'Đã nghỉ việc'.");
        }
        if (!DBConnection.isDemoMode()) {
            try (Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    for (String sql : new String[]{
                        "DELETE FROM tbl_TaiKhoan WHERE MaNV = ?",
                        "DELETE FROM tbl_BienBan WHERE MaNV = ?",
                        "DELETE FROM tbl_DonNghiPhep WHERE MaNV = ?",
                        "DELETE FROM tbl_NhanVien WHERE MaNV = ?"
                    }) {
                        try (PreparedStatement ps = conn.prepareStatement(sql)) {
                            ps.setString(1, maNV);
                            ps.executeUpdate();
                        }
                    }
                    conn.commit();
                    auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Xóa nhân viên", "Xóa nhân viên mã " + maNV);
                    return;
                } catch (SQLException inner) {
                    conn.rollback();
                    throw inner;
                }
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            DemoDataStore.TAI_KHOAN.removeIf(t -> t.getMaNV().equalsIgnoreCase(maNV));
            DemoDataStore.BIEN_BAN.removeIf(b -> b.getMaNV().equalsIgnoreCase(maNV));
            DemoDataStore.DON_NGHI_PHEP.removeIf(d -> d.getMaNV().equalsIgnoreCase(maNV));
            DemoDataStore.NHAN_VIEN.removeIf(n -> n.getMaNV().equalsIgnoreCase(maNV));
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Xóa nhân viên", "Xóa nhân viên mã " + maNV);
    }

    public void dieuChinhNgayCong(String maNV, int ngayCongMoi) {
        if (ngayCongMoi < 0 || ngayCongMoi > 31) {
            throw new IllegalArgumentException("Số ngày công trong tháng phải nằm trong khoảng 0 đến 31.");
        }
        if (!DBConnection.isDemoMode()) {
            String sql = "UPDATE tbl_NhanVien SET NgayCong = ? WHERE MaNV = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, ngayCongMoi);
                ps.setString(2, maNV);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Điều chỉnh chấm công",
                    "Cập nhật ngày công NV " + maNV + " = " + ngayCongMoi);
                return;
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            for (NhanVien nv : DemoDataStore.NHAN_VIEN) {
                if (nv.getMaNV().equalsIgnoreCase(maNV)) {
                    nv.setNgayCong(ngayCongMoi);
                    break;
                }
            }
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Điều chỉnh chấm công",
            "Cập nhật ngày công NV " + maNV + " = " + ngayCongMoi);
    }

    public Map<String, Long> thongKeNhanVien() {
        List<NhanVien> all = getAll();
        long tongNV = all.size();
        long dangLam = all.stream().filter(nv -> "Đang làm việc".equalsIgnoreCase(nv.getTrangThai())).count();
        long tongNgayCong = all.stream().mapToLong(NhanVien::getNgayCong).sum();
        BienBanDAO bbDAO = new BienBanDAO();
        var bienBans = bbDAO.getAll();
        long tongBienBan = bienBans.size();
        long tongBoiThuong = bienBans.stream().mapToLong(b -> b.getChiPhiBoiThuong()).sum();

        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("tongNhanVien", tongNV);
        stats.put("dangLamViec", dangLam);
        stats.put("nghiViec", tongNV - dangLam);
        stats.put("tongNgayCong", tongNgayCong);
        stats.put("tongBienBan", tongBienBan);
        stats.put("tongBoiThuong", tongBoiThuong);
        return stats;
    }

    private boolean hasRelatedSchedule(String maNV) {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT COUNT(1) FROM tbl_LichLam WHERE MaNV = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maNV);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            return DemoDataStore.LICH_LAM.stream().anyMatch(l -> l.getMaNV().equalsIgnoreCase(maNV));
        }
    }

    private void validateNhanVien(NhanVien nv, String excludeMaNV) {
        if (ValidationUtil.isBlank(nv.getMaNV()) || ValidationUtil.isBlank(nv.getHoTen())
                || ValidationUtil.isBlank(nv.getChucVu())) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ Mã nhân viên, Họ tên và Chức vụ.");
        }
        if (!ValidationUtil.isValidVietnamPhone(nv.getSdt())) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ (định dạng Việt Nam 10 số, bắt đầu bằng 03/05/07/08/09).");
        }
        if (nv.getNgayCong() < 0 || nv.getNgayCong() > 31) {
            throw new IllegalArgumentException("Số ngày công phải nằm trong khoảng 0 đến 31.");
        }
        if (existsBySdt(nv.getSdt(), excludeMaNV)) {
            throw new IllegalStateException("Số điện thoại '" + nv.getSdt() + "' đã được sử dụng bởi nhân viên khác.");
        }
    }
}
