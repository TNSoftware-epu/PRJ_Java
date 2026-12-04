package ui;

import dao.TaiKhoanDAO;
import database.DBConnection;
import model.TaiKhoan;
import ui.dialog.DbConfigDialog;
import util.SessionManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Màn hình Đăng nhập hệ thống Aura Media Studio.
 * Hỗ trợ xác thực SHA-256 + trạng thái 'Hoạt động', Cấu hình DB và Chế độ Demo Fallback.
 */
public class LoginFrame extends JFrame {

    private final JTextField txtUsername = new JTextField("ql_studio", 22);
    private final JPasswordField txtPassword = new JPasswordField("Studio@123", 22);
    private final JCheckBox chkDemoMode = new JCheckBox("Chạy chế độ Demo (Dữ liệu mẫu, không cần SQL Server)", DBConnection.isDemoMode());
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    public LoginFrame() {
        super("Đăng nhập — Hệ thống Quản lý Studio (Aura Media Studio)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 400);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Banner tiêu đề phía trên
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(UITheme.SIDEBAR_BG);
        banner.setBorder(new EmptyBorder(20, 24, 20, 24));
        JLabel lblBrand = new JLabel("AURA MEDIA STUDIO", SwingConstants.CENTER);
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblBrand.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel("Phần mềm Quản lý Studio chụp ảnh (Java Swing + SQL Server)", SwingConstants.CENTER);
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(new Color(148, 163, 184));
        banner.add(lblBrand, BorderLayout.CENTER);
        banner.add(lblSub, BorderLayout.SOUTH);
        root.add(banner, BorderLayout.NORTH);

        // Form đăng nhập
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(22, 32, 16, 32));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        g.gridx = 0; g.gridy = 0;
        JLabel lblUser = new JLabel("Tên đăng nhập:");
        lblUser.setFont(UITheme.FONT_BOLD);
        form.add(lblUser, g);

        g.gridy = 1;
        txtUsername.setFont(UITheme.FONT_REGULAR);
        txtUsername.setPreferredSize(new Dimension(0, 34));
        form.add(txtUsername, g);

        g.gridy = 2;
        JLabel lblPass = new JLabel("Mật khẩu:");
        lblPass.setFont(UITheme.FONT_BOLD);
        form.add(lblPass, g);

        g.gridy = 3;
        txtPassword.setFont(UITheme.FONT_REGULAR);
        txtPassword.setPreferredSize(new Dimension(0, 34));
        form.add(txtPassword, g);

        g.gridy = 4;
        chkDemoMode.setFont(UITheme.FONT_SMALL);
        chkDemoMode.setBackground(Color.WHITE);
        chkDemoMode.setForeground(UITheme.MUTED_TEXT);
        form.add(chkDemoMode, g);

        g.gridy = 5;
        JLabel lblHint = new JLabel("Tài khoản mẫu: ql_studio / tv_minhanh / photo_duy / kt_linh (MK: Studio@123)");
        lblHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblHint.setForeground(UITheme.MUTED_TEXT);
        form.add(lblHint, g);

        root.add(form, BorderLayout.CENTER);

        // Thanh nút hành động
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        actions.setBackground(UITheme.CONTENT_BG);
        actions.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_COLOR));

        JButton btnDbConfig = UITheme.createButton("Cấu hình DB", UITheme.MUTED_TEXT);
        JButton btnLogin = UITheme.createButton("Đăng nhập", UITheme.PRIMARY);

        btnDbConfig.addActionListener(e -> new DbConfigDialog(this).setVisible(true));
        btnLogin.addActionListener(e -> performLogin());
        txtPassword.addActionListener(e -> performLogin());

        actions.add(btnDbConfig);
        actions.add(btnLogin);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        DBConnection.setDemoMode(chkDemoMode.isSelected());

        // Nếu không bật Demo, kiểm tra nhanh SQL Server; nếu lỗi thì hỏi chuyển sang Demo Fallback
        if (!DBConnection.isDemoMode() && !DBConnection.testConnection()) {
            int choice = JOptionPane.showConfirmDialog(
                this,
                "Không thể kết nối Microsoft SQL Server (" + DBConnection.getHost() + ":" + DBConnection.getPort() + ").\n"
                + "Bạn có muốn chuyển sang Chế độ Demo (Dữ liệu mẫu) để tiếp tục sử dụng không?",
                "Chế độ Demo Fallback",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            DBConnection.setDemoMode(true);
            chkDemoMode.setSelected(true);
        }

        try {
            TaiKhoan user = taiKhoanDAO.dangNhap(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this,
                    "Tên đăng nhập hoặc mật khẩu không chính xác!",
                    "Đăng nhập thất bại", JOptionPane.ERROR_MESSAGE);
                return;
            }
            SessionManager.login(user);
            dispose();
            SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể đăng nhập", JOptionPane.WARNING_MESSAGE);
        }
    }
}
