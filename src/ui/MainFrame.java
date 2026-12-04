package ui;

import dao.AuditLogDAO;
import database.DBConnection;
import model.TaiKhoan;
import ui.panel.DonHangPanel;
import ui.panel.GoiChupPanel;
import ui.panel.KhachHangPanel;
import ui.panel.LichLamPanel;
import ui.panel.NhanVienPanel;
import ui.panel.TaiKhoanPanel;
import util.SessionManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;

/**
 * Cửa sổ chính của hệ thống Quản lý Studio:
 * Sidebar phân quyền RBAC bên trái + CardLayout 06 phân hệ bên phải + nút Đăng xuất.
 */
public class MainFrame extends JFrame {

    public static final String MOD_TAI_KHOAN  = "Quản lý Tài khoản";
    public static final String MOD_NHAN_VIEN  = "Quản lý Nhân viên";
    public static final String MOD_KHACH_HANG = "Quản lý Khách hàng";
    public static final String MOD_DON_HANG   = "Quản lý Đơn hàng";
    public static final String MOD_LICH_LAM   = "Quản lý Lịch làm";
    public static final String MOD_DICH_VU    = "Quản lý Dịch vụ (Gói chụp)";

    public static final String[] ALL_MODULES = {
        MOD_TAI_KHOAN, MOD_NHAN_VIEN, MOD_KHACH_HANG,
        MOD_DON_HANG, MOD_LICH_LAM, MOD_DICH_VU
    };

    private static final Map<String, Set<String>> RBAC = new HashMap<>();

    static {
        RBAC.put("QL Studio",   new LinkedHashSet<>(Arrays.asList(ALL_MODULES)));
        RBAC.put("NV tư vấn",   new LinkedHashSet<>(Arrays.asList(MOD_KHACH_HANG, MOD_DON_HANG, MOD_LICH_LAM, MOD_DICH_VU)));
        RBAC.put("Thợ chụp",    new LinkedHashSet<>(Arrays.asList(MOD_LICH_LAM, MOD_DON_HANG)));
        RBAC.put("QL Thiết bị", new LinkedHashSet<>(Arrays.asList(MOD_LICH_LAM, MOD_NHAN_VIEN)));
        RBAC.put("Kế toán",     new LinkedHashSet<>(Arrays.asList(MOD_DON_HANG, MOD_DICH_VU)));
    }

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public MainFrame() {
        super("Hệ thống Quản lý Studio chụp ảnh — Aura Media Studio");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1240, 740);
        setMinimumSize(new Dimension(1024, 640));
        setLocationRelativeTo(null);

        TaiKhoan currentUser = SessionManager.getCurrentUser();
        String role = currentUser != null ? currentUser.getVaiTro() : "QL Studio";
        Set<String> allowedModules = getAllowedModules(role);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.CONTENT_BG);

        // ===== SIDEBAR BÊN TRÁI =====
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(255, 0));
        sidebar.setBackground(UITheme.SIDEBAR_BG);

        // Header thông tin thương hiệu & người dùng
        JPanel userBox = new JPanel();
        userBox.setLayout(new BoxLayout(userBox, BoxLayout.Y_AXIS));
        userBox.setBackground(new Color(15, 23, 42));
        userBox.setBorder(new EmptyBorder(18, 16, 18, 16));

        JLabel lblApp = new JLabel("AURA MEDIA STUDIO");
        lblApp.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblApp.setForeground(Color.WHITE);

        String fullName = currentUser != null ? currentUser.getHoTenNV() : "Quản trị viên";
        JLabel lblName = new JLabel(fullName);
        lblName.setFont(UITheme.FONT_BOLD);
        lblName.setForeground(new Color(226, 232, 240));
        lblName.setBorder(new EmptyBorder(8, 0, 2, 0));

        String modeText = DBConnection.isDemoMode() ? "Chế độ Demo" : "SQL Server";
        JLabel lblRole = new JLabel("Vai trò: " + role + "  •  " + modeText);
        lblRole.setFont(UITheme.FONT_SMALL);
        lblRole.setForeground(new Color(148, 163, 184));

        userBox.add(lblApp);
        userBox.add(lblName);
        userBox.add(lblRole);
        sidebar.add(userBox, BorderLayout.NORTH);

        // Danh sách nút phân hệ (ẩn/hiện theo RBAC)
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setBackground(UITheme.SIDEBAR_BG);
        navList.setBorder(new EmptyBorder(14, 10, 14, 10));

        String firstAllowed = null;
        for (String mod : ALL_MODULES) {
            cardPanel.add(createModulePanel(mod), mod);

            if (!allowedModules.contains(mod)) {
                continue; // Ẩn hẳn phân hệ không thuộc quyền vai trò
            }
            if (firstAllowed == null) {
                firstAllowed = mod;
            }
            JButton btn = createSidebarButton(mod);
            btn.addActionListener(e -> switchModule(mod));
            navButtons.put(mod, btn);
            navList.add(btn);
            navList.add(Box.createVerticalStrut(6));
        }
        sidebar.add(navList, BorderLayout.CENTER);

        // Nút Đăng xuất ở chân Sidebar
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UITheme.SIDEBAR_BG);
        footer.setBorder(new EmptyBorder(12, 12, 16, 12));
        JButton btnLogout = UITheme.createButton("Đăng xuất", UITheme.DANGER);
        btnLogout.addActionListener(e -> performLogout());
        footer.add(btnLogout, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);

        root.add(sidebar, BorderLayout.WEST);

        // ===== KHU VỰC NỘI DUNG BÊN PHẢI (CardLayout) =====
        cardPanel.setBackground(UITheme.CONTENT_BG);
        root.add(cardPanel, BorderLayout.CENTER);

        setContentPane(root);

        if (firstAllowed != null) {
            switchModule(firstAllowed);
        }
    }

    /**
     * Cho phép Giai đoạn 4 nạp trực tiếp các Panel nghiệp vụ thật vào CardLayout.
     */
    public void registerModulePanel(String moduleKey, JPanel panel) {
        cardPanel.add(panel, moduleKey);
        cardPanel.revalidate();
        cardPanel.repaint();
    }

    public static Set<String> getAllowedModules(String role) {
        return RBAC.getOrDefault(role, Collections.emptySet());
    }

    private void switchModule(String mod) {
        cardLayout.show(cardPanel, mod);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(mod);
            entry.getValue().setBackground(active ? UITheme.SIDEBAR_ACTIVE : UITheme.SIDEBAR_BG);
        }
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(UITheme.SIDEBAR_BG);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(230, 42));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        return btn;
    }

    private JPanel createModulePanel(String mod) {
        return switch (mod) {
            case MOD_TAI_KHOAN  -> new TaiKhoanPanel();
            case MOD_NHAN_VIEN  -> new NhanVienPanel();
            case MOD_KHACH_HANG -> new KhachHangPanel();
            case MOD_DON_HANG   -> new DonHangPanel();
            case MOD_LICH_LAM   -> new LichLamPanel();
            case MOD_DICH_VU    -> new GoiChupPanel();
            default -> new JPanel();
        };
    }

    private void performLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc chắn muốn đăng xuất khỏi hệ thống?",
            "Xác nhận đăng xuất",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        auditLogDAO.ghiLog(SessionManager.getCurrentUsername(), "Đăng xuất", "Người dùng đăng xuất khỏi hệ thống");
        SessionManager.logout();
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
