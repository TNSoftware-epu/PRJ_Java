package dao;

import database.DBConnection;
import model.NhanVien;
import model.TaiKhoan;
import util.PasswordUtil;
import util.SessionManager;
import util.ValidationUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO phân hệ Quản lý Nhân viên (tbl_NhanVien): CRUD, kiểm tra trùng CCCD/SĐT, Transaction tạo kèm tài khoản & thống kê.
 */
public class NhanVienDAO {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public List<NhanVien> getAll() {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT MaNV, HoTen, CCCD, ChucVu, SDT, NgayCong, TrangThai FROM tbl_NhanVien ORDER BY MaNV";
            List<NhanVien> list = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new NhanVien(
                        rs.getString("MaNV"),
                        rs.getNString("HoTen"),
                        rs.getString("CCCD"),
                        rs.getNString("ChucVu"),
                        rs.getString("SDT"),
                        rs.getInt("NgayCong"),
                        rs.getNString("TrangThai")
                    ));
                }
                return list;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "tải danh sách nhân viên");
            }
        }
        synchronized (DemoDataStore.class) {
            return new ArrayList<>(DemoDataStore.NHAN_VIEN);
        }
    }

    public boolean existsByCccd(String cccd, String excludeMaNV) {
        if (ValidationUtil.isBlank(cccd)) return false;
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT COUNT(1) FROM tbl_NhanVien WHERE CCCD = ? AND (? IS NULL OR MaNV <> ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, cccd.trim());
                ps.setString(2, excludeMaNV);
                ps.setString(3, excludeMaNV);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "kiểm tra trùng CCCD");
            }
        }
        synchronized (DemoDataStore.class) {
            return DemoDataStore.NHAN_VIEN.stream().anyMatch(nv ->
                cccd.trim().equals(nv.getCccd()) && (excludeMaNV == null || !nv.getMaNV().equalsIgnoreCase(excludeMaNV))
            );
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
                throw DBConnection.translateSqlException(ex, "kiểm tra trùng SĐT nhân viên");
            }
        }
        synchronized (DemoDataStore.class) {
            return DemoDataStore.NHAN_VIEN.stream().anyMatch(nv ->
                nv.getSdt().equals(sdt.trim()) && (excludeMaNV == null || !nv.getMaNV().equalsIgnoreCase(excludeMaNV))
            );
        }
    }

    public void insert(NhanVien nv) {
        SessionManager.requireRole("QL Studio");
        validateNhanVien(nv, null);
        if (!DBConnection.isDemoMode()) {
            String sql = "INSERT INTO tbl_NhanVien (MaNV, HoTen, CCCD, ChucVu, SDT, NgayCong, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nv.getMaNV().trim());
                ps.setNString(2, nv.getHoTen().trim());
                ps.setString(3, nv.getCccd().trim());
                ps.setNString(4, nv.getChucVu().trim());
                ps.setString(5, nv.getSdt().trim());
                ps.setInt(6, nv.getNgayCong());
                ps.setNString(7, nv.getTrangThai());
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Thêm nhân viên",
                    "Thêm nhân viên " + nv.getMaNV() + " - " + nv.getHoTen());
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "thêm nhân viên");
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

    /**
     * Transaction gộp: Thêm nhân viên kèm tạo tài khoản trên cùng 1 kết nối, rollback toàn bộ nếu bước 2 lỗi.
     */
    public void insertWithAccount(NhanVien nv, TaiKhoan tk, String rawPassword) {
        SessionManager.requireRole("QL Studio");
        validateNhanVien(nv, null);
        TaiKhoanDAO tkDAO = new TaiKhoanDAO();
        tkDAO.validateNewAccount(tk, rawPassword);
        String hash = PasswordUtil.hashPassword(rawPassword);
        String trangThaiTK = ValidationUtil.isBlank(tk.getTrangThai()) ? "Hoạt động" : tk.getTrangThai();

        if (!DBConnection.isDemoMode()) {
            try (Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    String sqlNV = "INSERT INTO tbl_NhanVien (MaNV, HoTen, CCCD, ChucVu, SDT, NgayCong, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sqlNV)) {
                        ps.setString(1, nv.getMaNV().trim());
                        ps.setNString(2, nv.getHoTen().trim());
                        ps.setString(3, nv.getCccd().trim());
                        ps.setNString(4, nv.getChucVu().trim());
                        ps.setString(5, nv.getSdt().trim());
                        ps.setInt(6, nv.getNgayCong());
                        ps.setNString(7, nv.getTrangThai());
                        ps.executeUpdate();
                    }
                    String sqlTK = "INSERT INTO tbl_TaiKhoan (MaTK, MaNV, TenDangNhap, MatKhauHash, VaiTro, TrangThai) VALUES (?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sqlTK)) {
                        ps.setString(1, tk.getMaTK().trim());
                        ps.setString(2, nv.getMaNV().trim());
                        ps.setString(3, tk.getTenDangNhap().trim());
                        ps.setString(4, hash);
                        ps.setNString(5, tk.getVaiTro().trim());
                        ps.setNString(6, trangThaiTK);
                        ps.executeUpdate();
                    }
                    conn.commit();
                    auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Thêm nhân viên kèm TK",
                        "Thêm NV " + nv.getMaNV() + " và TK " + tk.getTenDangNhap());
                    return;
                } catch (SQLException inner) {
                    conn.rollback();
                    throw inner;
                }
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "thêm nhân viên kèm tài khoản");
            }
        }

        synchronized (DemoDataStore.class) {
            boolean dupNV = DemoDataStore.NHAN_VIEN.stream().anyMatch(x -> x.getMaNV().equalsIgnoreCase(nv.getMaNV().trim()));
            if (dupNV) throw new IllegalStateException("Mã nhân viên '" + nv.getMaNV() + "' đã tồn tại.");
            boolean dupTK = DemoDataStore.TAI_KHOAN.stream().anyMatch(x -> x.getMaTK().equalsIgnoreCase(tk.getMaTK().trim()));
            if (dupTK) throw new IllegalStateException("Mã tài khoản '" + tk.getMaTK() + "' đã tồn tại.");
            DemoDataStore.NHAN_VIEN.add(nv);
            DemoDataStore.TAI_KHOAN.add(new TaiKhoan(
                tk.getMaTK().trim(), nv.getMaNV().trim(), nv.getHoTen().trim(),
                tk.getTenDangNhap().trim(), hash, tk.getVaiTro().trim(), trangThaiTK
            ));
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Thêm nhân viên kèm TK",
            "Thêm NV " + nv.getMaNV() + " và TK " + tk.getTenDangNhap());
    }

    public void update(NhanVien nv) {
        SessionManager.requireRole("QL Studio");
        validateNhanVien(nv, nv.getMaNV());
        if (!DBConnection.isDemoMode()) {
            String sql = "UPDATE tbl_NhanVien SET HoTen = ?, CCCD = ?, ChucVu = ?, SDT = ?, NgayCong = ?, TrangThai = ? WHERE MaNV = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, nv.getHoTen().trim());
                ps.setString(2, nv.getCccd().trim());
                ps.setNString(3, nv.getChucVu().trim());
                ps.setString(4, nv.getSdt().trim());
                ps.setInt(5, nv.getNgayCong());
                ps.setNString(6, nv.getTrangThai());
                ps.setString(7, nv.getMaNV().trim());
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Cập nhật nhân viên",
                    "Cập nhật nhân viên " + nv.getMaNV() + " - " + nv.getHoTen());
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "cập nhật nhân viên");
            }
        }
        synchronized (DemoDataStore.class) {
            for (NhanVien x : DemoDataStore.NHAN_VIEN) {
                if (x.getMaNV().equalsIgnoreCase(nv.getMaNV())) {
                    x.capNhatThongTin(nv.getHoTen().trim(), nv.getSdt().trim());
                    x.setCccd(nv.getCccd().trim());
                    x.setChucVu(nv.getChucVu().trim());
                    x.setNgayCong(nv.getNgayCong());
                    x.setTrangThai(nv.getTrangThai());
                    break;
                }
            }
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Cập nhật nhân viên",
            "Cập nhật nhân viên " + nv.getMaNV() + " - " + nv.getHoTen());
    }

    public void delete(String maNV) {
        SessionManager.requireRole("QL Studio");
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
                throw DBConnection.translateSqlException(ex, "xóa nhân viên");
            }
        }
        synchronized (DemoDataStore.class) {
            DemoDataStore.TAI_KHOAN.removeIf(t -> t.getMaNV().equalsIgnoreCase(maNV));
            DemoDataStore.BIEN_BAN.removeIf(b -> b.getMaNV().equalsIgnoreCase(maNV));
            DemoDataStore.NHAN_VIEN.removeIf(n -> n.getMaNV().equalsIgnoreCase(maNV));
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Xóa nhân viên", "Xóa nhân viên mã " + maNV);
    }

    public void dieuChinhNgayCong(String maNV, int ngayCongMoi) {
        SessionManager.requireRole("QL Studio");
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
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Điều chỉnh ngày công",
                    "Cập nhật ngày công NV " + maNV + " = " + ngayCongMoi);
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "cập nhật ngày công");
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
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Điều chỉnh ngày công",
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
                throw DBConnection.translateSqlException(ex, "kiểm tra lịch làm liên kết");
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
        if (!ValidationUtil.isValidCccd(nv.getCccd())) {
            throw new IllegalArgumentException("Số CCCD không hợp lệ (bắt buộc đúng 12 chữ số).");
        }
        if (!ValidationUtil.isValidVietnamPhone(nv.getSdt())) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ (định dạng Việt Nam 10 số, bắt đầu bằng 03/05/07/08/09).");
        }
        if (nv.getNgayCong() < 0 || nv.getNgayCong() > 31) {
            throw new IllegalArgumentException("Số ngày công phải nằm trong khoảng 0 đến 31.");
        }
        if (existsByCccd(nv.getCccd(), excludeMaNV)) {
            throw new IllegalStateException("Số CCCD '" + nv.getCccd() + "' đã tồn tại ở nhân viên khác.");
        }
        if (existsBySdt(nv.getSdt(), excludeMaNV)) {
            throw new IllegalStateException("Số điện thoại '" + nv.getSdt() + "' đã được sử dụng bởi nhân viên khác.");
        }
    }
}
