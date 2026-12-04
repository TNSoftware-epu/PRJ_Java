package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Quản lý kết nối JDBC tới Microsoft SQL Server 2022
 * Hỗ trợ cấu hình động tại màn hình Đăng nhập và chuyển chế độ Demo Fallback.
 */
public final class DBConnection {

    private static String host = "localhost";
    private static String port = "1433";
    private static String databaseName = "QuanLyStudio";
    private static String user = "sa";
    private static String password = "123456";
    private static boolean demoMode = false;

    private DBConnection() {
    }

    public static String getJdbcUrl() {
        return String.format(
            "jdbc:sqlserver://%s:%s;databaseName=%s;encrypt=false;trustServerCertificate=true;loginTimeout=3;",
            host, port, databaseName
        );
    }

    public static void configure(String host, String port, String databaseName, String user, String password) {
        DBConnection.host = host.trim();
        DBConnection.port = port.trim();
        DBConnection.databaseName = databaseName.trim();
        DBConnection.user = user.trim();
        DBConnection.password = password;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getJdbcUrl(), user, password);
    }

    /**
     * Kiểm tra kết nối nhanh tới SQL Server mà không làm crash ứng dụng.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException ex) {
            return false;
        }
    }

    public static boolean isDemoMode() {
        return demoMode;
    }

    public static void setDemoMode(boolean demoMode) {
        DBConnection.demoMode = demoMode;
    }

    public static String getHost() { return host; }
    public static String getPort() { return port; }
    public static String getDatabaseName() { return databaseName; }
    public static String getUser() { return user; }
    public static String getPassword() { return password; }
}
