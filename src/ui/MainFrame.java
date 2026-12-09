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
 * Cửa sổ chính của hệ thống Quản lý Studio (hỗ trợ NetBeans GUI Builder Design tab).
 */
public class MainFrame extends javax.swing.JFrame {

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

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, JPanel> modulePanels = new LinkedHashMap<>();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public MainFrame() {
        initComponents();
        postInit();
    }

    private void postInit() {
        setSize(1240, 740);
        setMinimumSize(new Dimension(1024, 640));
        setLocationRelativeTo(null);

        pnlUserBox.setBorder(new EmptyBorder(18, 16, 18, 16));
        pnlNavList.setBorder(new EmptyBorder(14, 10, 14, 10));
        pnlFooter.setBorder(new EmptyBorder(12, 12, 16, 12));
        UITheme.styleActionButton(btnLogout);

        TaiKhoan currentUser = SessionManager.getCurrentUser();
        String role = currentUser != null ? currentUser.getVaiTro() : "QL Studio";
        String fullName = currentUser != null ? currentUser.getHoTenNV() : "Quản trị viên";
        String modeText = DBConnection.isDemoMode() ? "Chế độ Demo" : "SQL Server";
        lblName.setText(fullName);
        lblRole.setText("Vai trò: " + role + "  •  " + modeText);

        Set<String> allowedModules = getAllowedModules(role);
        String firstAllowed = null;
        for (String mod : ALL_MODULES) {
            if (!allowedModules.contains(mod)) {
                continue;
            }
            JPanel panel = createModulePanel(mod);
            modulePanels.put(mod, panel);
            cardPanel.add(panel, mod);
            if (firstAllowed == null) {
                firstAllowed = mod;
            }
            JButton btn = createSidebarButton(mod);
            btn.addActionListener(e -> switchModule(mod, true));
            navButtons.put(mod, btn);
            pnlNavList.add(btn);
            pnlNavList.add(Box.createVerticalStrut(6));
        }
        if (firstAllowed != null) {
            switchModule(firstAllowed, false);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlSidebar = new javax.swing.JPanel();
        pnlUserBox = new javax.swing.JPanel();
        lblApp = new javax.swing.JLabel();
        lblName = new javax.swing.JLabel();
        lblRole = new javax.swing.JLabel();
        pnlNavList = new javax.swing.JPanel();
        pnlFooter = new javax.swing.JPanel();
        btnLogout = new javax.swing.JButton();
        cardPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Hệ thống Quản lý Studio chụp ảnh — Aura Media Studio");

        pnlSidebar.setBackground(new java.awt.Color(30, 41, 59));
        pnlSidebar.setPreferredSize(new java.awt.Dimension(255, 720));
        pnlSidebar.setLayout(new java.awt.BorderLayout());

        pnlUserBox.setBackground(new java.awt.Color(15, 23, 42));
        pnlUserBox.setLayout(new java.awt.GridLayout(3, 1, 0, 4));

        lblApp.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblApp.setForeground(new java.awt.Color(255, 255, 255));
        lblApp.setText("AURA MEDIA STUDIO");
        pnlUserBox.add(lblApp);

        lblName.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblName.setForeground(new java.awt.Color(226, 232, 240));
        lblName.setText("Nguyễn Hoàng Nam");
        pnlUserBox.add(lblName);

        lblRole.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblRole.setForeground(new java.awt.Color(148, 163, 184));
        lblRole.setText("Vai trò: QL Studio");
        pnlUserBox.add(lblRole);

        pnlSidebar.add(pnlUserBox, java.awt.BorderLayout.NORTH);

        pnlNavList.setBackground(new java.awt.Color(30, 41, 59));
        pnlNavList.setLayout(new javax.swing.BoxLayout(pnlNavList, javax.swing.BoxLayout.Y_AXIS));
        pnlSidebar.add(pnlNavList, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(30, 41, 59));
        pnlFooter.setLayout(new java.awt.BorderLayout());

        btnLogout.setBackground(new java.awt.Color(220, 38, 38));
        btnLogout.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnLogout.setForeground(new java.awt.Color(255, 255, 255));
        btnLogout.setText("Đăng xuất");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        pnlFooter.add(btnLogout, java.awt.BorderLayout.CENTER);

        pnlSidebar.add(pnlFooter, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlSidebar, java.awt.BorderLayout.WEST);

        cardPanel.setBackground(new java.awt.Color(248, 250, 252));
        cardPanel.setLayout(new java.awt.CardLayout());
        getContentPane().add(cardPanel, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        performLogout();
    }//GEN-LAST:event_btnLogoutActionPerformed

    public void registerModulePanel(String moduleKey, JPanel panel) {
        modulePanels.put(moduleKey, panel);
        cardPanel.add(panel, moduleKey);
        cardPanel.revalidate();
        cardPanel.repaint();
    }

    public static Set<String> getAllowedModules(String role) {
        return RBAC.getOrDefault(role, Collections.emptySet());
    }

    private void switchModule(String mod, boolean refresh) {
        if (refresh) {
            refreshModulePanel(modulePanels.get(mod));
        }
        ((CardLayout) cardPanel.getLayout()).show(cardPanel, mod);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(mod);
            entry.getValue().setBackground(active ? UITheme.SIDEBAR_ACTIVE : UITheme.SIDEBAR_BG);
        }
    }

    private void refreshModulePanel(JPanel panel) {
        if (panel instanceof TaiKhoanPanel tk) {
            tk.loadTaiKhoan();
            tk.loadAuditLogs();
        } else if (panel instanceof NhanVienPanel nv) {
            nv.refreshAll();
        } else if (panel instanceof KhachHangPanel kh) {
            kh.loadData();
        } else if (panel instanceof DonHangPanel dh) {
            dh.loadData();
        } else if (panel instanceof LichLamPanel ll) {
            ll.loadData(null, null);
        } else if (panel instanceof GoiChupPanel gc) {
            gc.loadData();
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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLogout;
    private javax.swing.JPanel cardPanel;
    private javax.swing.JLabel lblApp;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblRole;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlNavList;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlUserBox;
    // End of variables declaration//GEN-END:variables
}
