package dao;

import database.DBConnection;
import model.DonNghiPhep;
import util.SessionManager;
import util.ValidationUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO quản lý Đơn nghỉ phép nhân viên (tbl_DonNghiPhep).
 */
public class DonNghiPhepDAO {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public List<DonNghiPhep> getAll() {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT dp.MaDon, dp.MaNV, nv.HoTen, dp.TuNgay, dp.DenNgay, dp.LyDo, dp.TrangThai " +
                         "FROM tbl_DonNghiPhep dp " +
                         "INNER JOIN tbl_NhanVien nv ON dp.MaNV = nv.MaNV " +
                         "ORDER BY dp.TuNgay DESC, dp.MaDon DESC";
            List<DonNghiPhep> list = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date tu = rs.getDate("TuNgay");
                    Date den = rs.getDate("DenNgay");
                    list.add(new DonNghiPhep(
                        rs.getString("MaDon"),
                        rs.getString("MaNV"),
                        rs.getNString("HoTen"),
                        tu != null ? tu.toLocalDate() : LocalDate.now(),
                        den != null ? den.toLocalDate() : LocalDate.now(),
                        rs.getNString("LyDo"),
                        rs.getNString("TrangThai")
                    ));
                }
                return list;
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            List<DonNghiPhep> res = new ArrayList<>();
            for (DonNghiPhep d : DemoDataStore.DON_NGHI_PHEP) {
                d.setHoTenNV(DemoDataStore.findTenNhanVien(d.getMaNV()));
                res.add(d);
            }
            return res;
        }
    }

    public void insert(DonNghiPhep don) {
        if (ValidationUtil.isBlank(don.getMaDon()) || ValidationUtil.isBlank(don.getMaNV())
                || ValidationUtil.isBlank(don.getLyDo()) || don.getTuNgay() == null || don.getDenNgay() == null) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ thông tin đơn nghỉ phép.");
        }
        if (don.getDenNgay().isBefore(don.getTuNgay())) {
            throw new IllegalArgumentException("Ngày kết thúc không được nhỏ hơn ngày bắt đầu nghỉ.");
        }
        String tt = ValidationUtil.isBlank(don.getTrangThai()) ? "Chờ duyệt" : don.getTrangThai();
        if (!DBConnection.isDemoMode()) {
            String sql = "INSERT INTO tbl_DonNghiPhep (MaDon, MaNV, TuNgay, DenNgay, LyDo, TrangThai) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, don.getMaDon().trim());
                ps.setString(2, don.getMaNV().trim());
                ps.setDate(3, Date.valueOf(don.getTuNgay()));
                ps.setDate(4, Date.valueOf(don.getDenNgay()));
                ps.setNString(5, don.getLyDo().trim());
                ps.setNString(6, tt);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Tạo đơn nghỉ phép", "Tạo đơn " + don.getMaDon());
                return;
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            boolean dup = DemoDataStore.DON_NGHI_PHEP.stream().anyMatch(x -> x.getMaDon().equalsIgnoreCase(don.getMaDon().trim()));
            if (dup) {
                throw new IllegalStateException("Mã đơn nghỉ phép '" + don.getMaDon() + "' đã tồn tại.");
            }
            don.setTrangThai(tt);
            don.setHoTenNV(DemoDataStore.findTenNhanVien(don.getMaNV().trim()));
            DemoDataStore.DON_NGHI_PHEP.add(don);
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Tạo đơn nghỉ phép", "Tạo đơn " + don.getMaDon());
    }

    public void duyetDon(String maDon, String trangThaiMoi) {
        if (!"Đã duyệt".equals(trangThaiMoi) && !"Từ chối".equals(trangThaiMoi)) {
            throw new IllegalArgumentException("Trạng thái duyệt phải là 'Đã duyệt' hoặc 'Từ chối'.");
        }
        if (!DBConnection.isDemoMode()) {
            String sql = "UPDATE tbl_DonNghiPhep SET TrangThai = ? WHERE MaDon = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, trangThaiMoi);
                ps.setString(2, maDon);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Duyệt đơn nghỉ phép",
                    "Đơn " + maDon + " -> " + trangThaiMoi);
                return;
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            for (DonNghiPhep d : DemoDataStore.DON_NGHI_PHEP) {
                if (d.getMaDon().equalsIgnoreCase(maDon)) {
                    d.setTrangThai(trangThaiMoi);
                    break;
                }
            }
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Duyệt đơn nghỉ phép",
            "Đơn " + maDon + " -> " + trangThaiMoi);
    }

    public void delete(String maDon) {
        if (!DBConnection.isDemoMode()) {
            String sql = "DELETE FROM tbl_DonNghiPhep WHERE MaDon = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maDon);
                ps.executeUpdate();
                auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Xóa đơn nghỉ phép", "Xóa đơn " + maDon);
                return;
            } catch (SQLException ex) {
                DBConnection.setDemoMode(true);
            }
        }
        synchronized (DemoDataStore.class) {
            DemoDataStore.DON_NGHI_PHEP.removeIf(d -> d.getMaDon().equalsIgnoreCase(maDon));
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Xóa đơn nghỉ phép", "Xóa đơn " + maDon);
    }
}
