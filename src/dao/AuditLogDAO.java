package dao;

import database.DBConnection;
import model.AuditLog;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * DAO quản lý Nhật ký hoạt động người dùng (tbl_AuditLog).
 */
public class AuditLogDAO {

    public void ghiLog(String tenDangNhap, String hanhDong, String chiTiet) {
        if (!DBConnection.isDemoMode()) {
            String sql = "INSERT INTO tbl_AuditLog (TenDangNhap, HanhDong, ChiTiet) VALUES (?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, tenDangNhap);
                ps.setNString(2, hanhDong);
                ps.setNString(3, chiTiet);
                ps.executeUpdate();
                return;
            } catch (SQLException ex) {
                // Ghi log phụ không được làm mất chế độ SQL Server thật
                System.err.println("[AuditLog] Không ghi được nhật ký vào SQL Server: " + ex.getMessage());
                return;
            }
        }
        synchronized (DemoDataStore.class) {
            DemoDataStore.AUDIT_LOGS.add(0, new AuditLog(
                DemoDataStore.nextLogId(), tenDangNhap, hanhDong, chiTiet, LocalDateTime.now()
            ));
        }
    }

    public List<AuditLog> getAll() {
        if (!DBConnection.isDemoMode()) {
            String sql = "SELECT MaLog, TenDangNhap, HanhDong, ChiTiet, ThoiGian " +
                         "FROM tbl_AuditLog ORDER BY ThoiGian DESC, MaLog DESC";
            List<AuditLog> list = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("ThoiGian");
                    list.add(new AuditLog(
                        rs.getInt("MaLog"),
                        rs.getString("TenDangNhap"),
                        rs.getNString("HanhDong"),
                        rs.getNString("ChiTiet"),
                        ts != null ? ts.toLocalDateTime() : LocalDateTime.now()
                    ));
                }
                return list;
            } catch (SQLException ex) {
                throw DBConnection.translateSqlException(ex, "tải nhật ký hệ thống");
            }
        }
        synchronized (DemoDataStore.class) {
            List<AuditLog> copy = new ArrayList<>(DemoDataStore.AUDIT_LOGS);
            copy.sort((a, b) -> Integer.compare(b.getMaLog(), a.getMaLog()));
            return Collections.unmodifiableList(copy);
        }
    }
}
