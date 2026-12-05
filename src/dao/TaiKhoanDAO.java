package dao;

import database.DBConnection;
import model.TaiKhoan;
import util.PasswordUtil;
import util.SessionManager;
import util.ValidationUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO phân hệ Quản lý Tài khoản nhân viên & Xác thực đăng nhập (tbl_TaiKhoan).
 */
public class TaiKhoanDAO {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    /**
     * Xác thực đăng nhập: kiểm tra TrangThai = N'Hoạt động' và đối chiếu PBKDF2WithHmacSHA256.
     */
    public TaiKhoan dangNhap(String tenDangNhap, String rawPassword) {
        if (ValidationUtil.isBlank(tenDangNhap) || ValidationUtil.isBlank(rawPassword)) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
        }
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT tk.MaTK, tk.MaNV, nv.HoTen, tk.TenDangNhap, tk.MatKhauHash, tk.VaiTro, tk.TrangThai " +
                         "FROM tbl_TaiKhoan tk " +
                         "INNER JOIN tbl_NhanVien nv ON tk.MaNV = nv.MaNV " +
                         "WHERE tk.TenDangNhap = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, tenDangNhap.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    String trangThai = rs.getNString("TrangThai");
                    String storedHash = rs.getString("MatKhauHash");
                    if (!"Hoạt động".equalsIgnoreCase(trangThai)) {
                        throw new IllegalStateException("Tài khoản đã bị khóa hoặc ngừng hoạt động. Vui lòng liên hệ QL Studio.");
                    }
                    if (!PasswordUtil.matches(rawPassword, storedHash)) {
                        return null;
                    }
                    TaiKhoan tk = new TaiKhoan(
                        rs.getString("MaTK"),
                        rs.getString("MaNV"),
                        rs.getNString("HoTen"),
                        rs.getString("TenDangNhap"),
                        storedHash,
                        rs.getNString("VaiTro"),
                        trangThai
                    );
                    auditLogDAO.ghiLog(tk.getTenDangNhap(), "Đăng nhập", "Đăng nhập hệ thống thành công (SQL Server)");
                    return tk;
                }
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "đăng nhập hệ thống");
            }
        }

        synchronized (DemoDataStore.class) {
            for (TaiKhoan tk : DemoDataStore.TAI_KHOAN) {
                if (tk.getTenDangNhap().equalsIgnoreCase(tenDangNhap.trim())) {
                    if (!"Hoạt động".equalsIgnoreCase(tk.getTrangThai())) {
                        throw new IllegalStateException("Tài khoản đã bị khóa hoặc ngừng hoạt động. Vui lòng liên hệ QL Studio.");
                    }
                    if (!PasswordUtil.matches(rawPassword, tk.getMatKhauHash())) {
                        return null;
                    }
                    auditLogDAO.ghiLog(tk.getTenDangNhap(), "Đăng nhập", "Đăng nhập hệ thống thành công (Chế độ Demo)");
                    return tk;
                }
            }
        }
        return null;
    }

    public List<TaiKhoan> getAll() {
        SessionManager.requireRole("QL Studio");
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT tk.MaTK, tk.MaNV, nv.HoTen, tk.TenDangNhap, tk.MatKhauHash, tk.VaiTro, tk.TrangThai " +
                         "FROM tbl_TaiKhoan tk " +
                         "INNER JOIN tbl_NhanVien nv ON tk.MaNV = nv.MaNV " +
                         "ORDER BY tk.MaTK";
            List<TaiKhoan> list = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TaiKhoan(
                        rs.getString("MaTK"),
                        rs.getString("MaNV"),
                        rs.getNString("HoTen"),
                        rs.getString("TenDangNhap"),
                        rs.getString("MatKhauHash"),
                        rs.getNString("VaiTro"),
                        rs.getNString("TrangThai")
                    ));
                }
                return list;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "tải danh sách tài khoản");
            }
        }
        synchronized (DemoDataStore.class) {
            List<TaiKhoan> res = new ArrayList<>();
            for (TaiKhoan tk : DemoDataStore.TAI_KHOAN) {
                tk.setHoTenNV(DemoDataStore.findTenNhanVien(tk.getMaNV()));
                res.add(tk);
            }
            return res;
        }
    }

    public boolean existsByUsername(String tenDangNhap, String excludeMaTK) {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT COUNT(1) FROM tbl_TaiKhoan WHERE TenDangNhap = ? AND (? IS NULL OR MaTK <> ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, tenDangNhap.trim());
                ps.setString(2, excludeMaTK);
                ps.setString(3, excludeMaTK);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "kiểm tra trùng tên đăng nhập");
            }
        }
        synchronized (DemoDataStore.class) {
            return DemoDataStore.TAI_KHOAN.stream().anyMatch(tk ->
                tk.getTenDangNhap().equalsIgnoreCase(tenDangNhap.trim())
                && (excludeMaTK == null || !tk.getMaTK().equalsIgnoreCase(excludeMaTK))
            );
        }
    }

    public void taoTaiKhoan(TaiKhoan tk, String rawPassword) {
        SessionManager.requireRole("QL Studio");
        validateNewAccount(tk, rawPassword);
        String hash = PasswordUtil.hashPassword(rawPassword);
        String trangThai = ValidationUtil.isBlank(tk.getTrangThai()) ? "Hoạt động" : tk.getTrangThai();

        if (!DBConnection.isDemoMode()) {
            String sql = "INSERT INTO tbl_TaiKhoan (MaTK, MaNV, TenDangNhap, MatKhauHash, VaiTro, TrangThai) " +
                         "VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, tk.getMaTK().trim());
                ps.setString(2, tk.getMaNV().trim());
                ps.setString(3, tk.getTenDangNhap().trim());
                ps.setString(4, hash);
                ps.setNString(5, tk.getVaiTro().trim());
                ps.setNString(6, trangThai);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Tạo tài khoản",
                    "Tạo tài khoản " + tk.getTenDangNhap() + " (Vai trò: " + tk.getVaiTro() + ")");
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "tạo tài khoản mới");
            }
        }

        synchronized (DemoDataStore.class) {
            boolean dupId = DemoDataStore.TAI_KHOAN.stream().anyMatch(x -> x.getMaTK().equalsIgnoreCase(tk.getMaTK().trim()));
            if (dupId) {
                throw new IllegalStateException("Mã tài khoản '" + tk.getMaTK() + "' đã tồn tại.");
            }
            DemoDataStore.TAI_KHOAN.add(new TaiKhoan(
                tk.getMaTK().trim(),
                tk.getMaNV().trim(),
                DemoDataStore.findTenNhanVien(tk.getMaNV().trim()),
                tk.getTenDangNhap().trim(),
                hash,
                tk.getVaiTro().trim(),
                trangThai
            ));
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Tạo tài khoản",
            "Tạo tài khoản " + tk.getTenDangNhap() + " (Vai trò: " + tk.getVaiTro() + ")");
    }

    public void validateNewAccount(TaiKhoan tk, String rawPassword) {
        if (ValidationUtil.isBlank(tk.getMaTK()) || ValidationUtil.isBlank(tk.getMaNV())
                || ValidationUtil.isBlank(tk.getTenDangNhap()) || ValidationUtil.isBlank(tk.getVaiTro())) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ Mã TK, Nhân viên, Tên đăng nhập và Vai trò.");
        }
        if (!PasswordUtil.isStrongPassword(rawPassword)) {
            throw new IllegalArgumentException(PasswordUtil.getStrengthRuleMessage());
        }
        if (existsByUsername(tk.getTenDangNhap(), null)) {
            throw new IllegalStateException("Tên đăng nhập '" + tk.getTenDangNhap() + "' đã tồn tại trong hệ thống.");
        }
    }

    public void capNhatTaiKhoan(String maTK, String vaiTroMoi, String trangThaiMoi) {
        SessionManager.requireRole("QL Studio");
        if (ValidationUtil.isBlank(vaiTroMoi) || ValidationUtil.isBlank(trangThaiMoi)) {
            throw new IllegalArgumentException("Vai trò và trạng thái không được để trống.");
        }
        if (SessionManager.getCurrentUser() != null
                && SessionManager.getCurrentUser().getMaTK().equalsIgnoreCase(maTK)
                && !"Hoạt động".equalsIgnoreCase(trangThaiMoi)) {
            throw new IllegalStateException("Không thể tự khóa tài khoản đang đăng nhập.");
        }
        if (!DBConnection.isDemoMode()) {
            String sql = "UPDATE tbl_TaiKhoan SET VaiTro = ?, TrangThai = ? WHERE MaTK = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, vaiTroMoi);
                ps.setNString(2, trangThaiMoi);
                ps.setString(3, maTK);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Cập nhật tài khoản",
                    "Cập nhật mã TK " + maTK + " (Vai trò: " + vaiTroMoi + ", Trạng thái: " + trangThaiMoi + ")");
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "cập nhật tài khoản");
            }
        }
        synchronized (DemoDataStore.class) {
            for (TaiKhoan tk : DemoDataStore.TAI_KHOAN) {
                if (tk.getMaTK().equalsIgnoreCase(maTK)) {
                    tk.setVaiTro(vaiTroMoi);
                    tk.setTrangThai(trangThaiMoi);
                    break;
                }
            }
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Cập nhật tài khoản",
            "Cập nhật mã TK " + maTK + " (Vai trò: " + vaiTroMoi + ", Trạng thái: " + trangThaiMoi + ")");
    }

    public void capNhatTrangThai(String maTK, String trangThaiMoi) {
        SessionManager.requireRole("QL Studio");
        if (SessionManager.getCurrentUser() != null
                && SessionManager.getCurrentUser().getMaTK().equalsIgnoreCase(maTK)
                && !"Hoạt động".equalsIgnoreCase(trangThaiMoi)) {
            throw new IllegalStateException("Không thể tự khóa tài khoản đang đăng nhập.");
        }
        if (!DBConnection.isDemoMode()) {
            String sql = "UPDATE tbl_TaiKhoan SET TrangThai = ? WHERE MaTK = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, trangThaiMoi);
                ps.setString(2, maTK);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Cập nhật trạng thái TK",
                    "Đổi trạng thái mã TK " + maTK + " -> " + trangThaiMoi);
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "đổi trạng thái tài khoản");
            }
        }
        synchronized (DemoDataStore.class) {
            for (TaiKhoan tk : DemoDataStore.TAI_KHOAN) {
                if (tk.getMaTK().equalsIgnoreCase(maTK)) {
                    tk.setTrangThai(trangThaiMoi);
                    break;
                }
            }
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Cập nhật trạng thái TK",
            "Đổi trạng thái mã TK " + maTK + " -> " + trangThaiMoi);
    }

    public void capNhatVaiTro(String maTK, String vaiTroMoi) {
        SessionManager.requireRole("QL Studio");
        if (ValidationUtil.isBlank(vaiTroMoi)) {
            throw new IllegalArgumentException("Vai trò không được để trống.");
        }
        if (!DBConnection.isDemoMode()) {
            String sql = "UPDATE tbl_TaiKhoan SET VaiTro = ? WHERE MaTK = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, vaiTroMoi);
                ps.setString(2, maTK);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Phân quyền RBAC",
                    "Cập nhật vai trò mã TK " + maTK + " -> " + vaiTroMoi);
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "phân quyền tài khoản");
            }
        }
        synchronized (DemoDataStore.class) {
            for (TaiKhoan tk : DemoDataStore.TAI_KHOAN) {
                if (tk.getMaTK().equalsIgnoreCase(maTK)) {
                    tk.setVaiTro(vaiTroMoi);
                    break;
                }
            }
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Phân quyền RBAC",
            "Cập nhật vai trò mã TK " + maTK + " -> " + vaiTroMoi);
    }

    public void datLaiMatKhau(String maTK, String newRawPassword) {
        SessionManager.requireRole("QL Studio");
        if (!PasswordUtil.isStrongPassword(newRawPassword)) {
            throw new IllegalArgumentException(PasswordUtil.getStrengthRuleMessage());
        }
        String newHash = PasswordUtil.hashPassword(newRawPassword);
        if (!DBConnection.isDemoMode()) {
            String sql = "UPDATE tbl_TaiKhoan SET MatKhauHash = ? WHERE MaTK = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, newHash);
                ps.setString(2, maTK);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Đặt lại mật khẩu",
                    "Đặt lại mật khẩu cho mã TK " + maTK);
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "đặt lại mật khẩu");
            }
        }
        synchronized (DemoDataStore.class) {
            for (TaiKhoan tk : DemoDataStore.TAI_KHOAN) {
                if (tk.getMaTK().equalsIgnoreCase(maTK)) {
                    tk.setMatKhauHash(newHash);
                    break;
                }
            }
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Đặt lại mật khẩu",
            "Đặt lại mật khẩu cho mã TK " + maTK);
    }
}
