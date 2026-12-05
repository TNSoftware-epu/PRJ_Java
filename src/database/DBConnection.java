package database;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Quản lý kết nối JDBC tới Microsoft SQL Server 2022.
 * Đọc cấu hình từ file ngoài config/db.properties (không hardcode mật khẩu trong mã nguồn).
 */
public final class DBConnection {

    private static final Path CONFIG_PATH = Path.of("config", "db.properties");

    private static String host = "localhost";
    private static String port = "1433";
    private static String databaseName = "QuanLyStudio";
    private static String user = "sa";
    private static String password = "";
    private static boolean demoMode = false;

    static {
        loadFromConfigFile();
    }

    private DBConnection() {
    }

    public static void loadFromConfigFile() {
        if (!Files.isRegularFile(CONFIG_PATH)) {
            return;
        }
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_PATH.toFile())) {
            props.load(fis);
            host = props.getProperty("db.host", host).trim();
            port = props.getProperty("db.port", port).trim();
            databaseName = props.getProperty("db.name", databaseName).trim();
            user = props.getProperty("db.user", user).trim();
            password = props.getProperty("db.password", password);
        } catch (IOException ignored) {
            // Giữ giá trị mặc định nếu không đọc được file cấu hình ngoài
        }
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
     * Kiểm tra kết nối nhanh tới SQL Server (chỉ dùng tại LoginFrame / DbConfigDialog).
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException ex) {
            return false;
        }
    }

    /**
     * Chuyển đổi mã lỗi SQL Server sang thông báo nghiệp vụ rõ ràng (tuyệt đối không âm thầm chuyển sang Demo).
     */
    public static RuntimeException translateSqlException(SQLException ex, String action) {
        int code = ex.getErrorCode();
        if (code == 2627 || code == 2601) {
            return new IllegalArgumentException("Dữ liệu bị trùng khóa chính hoặc giá trị duy nhất khi " + action + ".");
        }
        if (code == 547) {
            return new IllegalStateException("Vi phạm ràng buộc khóa ngoại hoặc điều kiện kiểm tra (CHECK) khi " + action + ".");
        }
        if (code == 515) {
            return new IllegalArgumentException("Thiếu dữ liệu bắt buộc (NOT NULL) khi " + action + ".");
        }
        return new IllegalStateException("Lỗi SQL Server khi " + action + ": " + ex.getMessage(), ex);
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
