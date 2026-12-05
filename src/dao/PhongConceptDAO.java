package dao;

import database.DBConnection;
import model.PhongConcept;
import util.SessionManager;
import util.ValidationUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO quản lý danh mục Phòng chụp Concept (tbl_PhongConcept).
 */
public class PhongConceptDAO {

    public List<PhongConcept> getAll() {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT MaPhong, TenPhong, GiaTheoGio, TrangThai FROM tbl_PhongConcept ORDER BY MaPhong";
            List<PhongConcept> list = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new PhongConcept(
                        rs.getString("MaPhong"),
                        rs.getNString("TenPhong"),
                        rs.getLong("GiaTheoGio"),
                        rs.getNString("TrangThai")
                    ));
                }
                return list;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "tải danh sách phòng concept");
            }
        }
        synchronized (DemoDataStore.class) {
            return new ArrayList<>(DemoDataStore.PHONG_CONCEPT);
        }
    }

    public void insert(PhongConcept p) {
        SessionManager.requireRole("QL Studio", "QL Thiết bị");
        if (ValidationUtil.isBlank(p.getMaPhong()) || ValidationUtil.isBlank(p.getTenPhong()) || p.getGiaTheoGio() < 0) {
            throw new IllegalArgumentException("Thông tin phòng concept không hợp lệ.");
        }
        if (!DBConnection.isDemoMode()) {
            String sql = "INSERT INTO tbl_PhongConcept (MaPhong, TenPhong, GiaTheoGio, TrangThai) VALUES (?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getMaPhong().trim());
                ps.setNString(2, p.getTenPhong().trim());
                ps.setLong(3, p.getGiaTheoGio());
                ps.setNString(4, p.getTrangThai());
                ps.executeUpdate();
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "thêm phòng concept");
            }
        }
        synchronized (DemoDataStore.class) {
            DemoDataStore.PHONG_CONCEPT.add(p);
        }
    }

    public void update(PhongConcept p) {
        SessionManager.requireRole("QL Studio", "QL Thiết bị");
        if (!DBConnection.isDemoMode()) {
            String sql = "UPDATE tbl_PhongConcept SET TenPhong = ?, GiaTheoGio = ?, TrangThai = ? WHERE MaPhong = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, p.getTenPhong().trim());
                ps.setLong(2, p.getGiaTheoGio());
                ps.setNString(3, p.getTrangThai());
                ps.setString(4, p.getMaPhong().trim());
                ps.executeUpdate();
                return;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "cập nhật phòng concept");
            }
        }
        synchronized (DemoDataStore.class) {
            for (PhongConcept x : DemoDataStore.PHONG_CONCEPT) {
                if (x.getMaPhong().equalsIgnoreCase(p.getMaPhong())) {
                    x.setTenPhong(p.getTenPhong().trim());
                    x.setGiaTheoGio(p.getGiaTheoGio());
                    x.setTrangThai(p.getTrangThai());
                    break;
                }
            }
        }
    }
}
