import ui.LoginFrame;
import ui.UITheme;

import javax.swing.*;

/**
 * Điểm khởi chạy ứng dụng Desktop Quản lý Studio (Aura Media Studio).
 * Cấu hình FlatLaf + Font UTF-8 trước khi hiển thị LoginFrame.
 */
public class Main {
    public static void main(String[] args) {
        System.setProperty("file.encoding", "UTF-8");
        SwingUtilities.invokeLater(() -> {
            UITheme.applyGlobalLookAndFeel();
            new LoginFrame().setVisible(true);
        });
    }
}
