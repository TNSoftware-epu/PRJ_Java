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
 * Màn hình Đăng nhập hệ thống Aura Media Studio (hỗ trợ NetBeans GUI Builder Design tab).
 */
public class LoginFrame extends javax.swing.JFrame {

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    public LoginFrame() {
        initComponents();
        postInit();
    }

    private void postInit() {
        setSize(480, 410);
        setLocationRelativeTo(null);
        pnlBanner.setBorder(new EmptyBorder(20, 24, 20, 24));
        pnlForm.setBorder(new EmptyBorder(18, 32, 12, 32));
        pnlActions.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_COLOR));
        chkDemoMode.setSelected(DBConnection.isDemoMode());
        chkDemoMode.setForeground(UITheme.MUTED_TEXT);
        lblHint.setForeground(UITheme.MUTED_TEXT);
        styleBtn(btnDbConfig);
        styleBtn(btnLogin);
    }

    private void styleBtn(JButton btn) {
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlBanner = new javax.swing.JPanel();
        lblBrand = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        pnlForm = new javax.swing.JPanel();
        lblUser = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblPass = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();
        chkDemoMode = new javax.swing.JCheckBox();
        lblHint = new javax.swing.JLabel();
        pnlActions = new javax.swing.JPanel();
        btnDbConfig = new javax.swing.JButton();
        btnLogin = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Đăng nhập — Hệ thống Quản lý Studio (Aura Media Studio)");
        setResizable(false);

        pnlBanner.setBackground(new java.awt.Color(30, 41, 59));
        pnlBanner.setLayout(new java.awt.BorderLayout());

        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 22));
        lblBrand.setForeground(new java.awt.Color(255, 255, 255));
        lblBrand.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBrand.setText("AURA MEDIA STUDIO");
        pnlBanner.add(lblBrand, java.awt.BorderLayout.CENTER);

        lblSub.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblSub.setForeground(new java.awt.Color(148, 163, 184));
        lblSub.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSub.setText("Phần mềm Quản lý Studio chụp ảnh (Java Swing + SQL Server)");
        pnlBanner.add(lblSub, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlBanner, java.awt.BorderLayout.NORTH);

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));
        pnlForm.setLayout(new java.awt.GridLayout(6, 1, 0, 6));

        lblUser.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblUser.setText("Tên đăng nhập:");
        pnlForm.add(lblUser);

        txtUsername.setText("ql_studio");
        pnlForm.add(txtUsername);

        lblPass.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblPass.setText("Mật khẩu:");
        pnlForm.add(lblPass);

        txtPassword.setText("Studio@123");
        txtPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPasswordActionPerformed(evt);
            }
        });
        pnlForm.add(txtPassword);

        chkDemoMode.setBackground(new java.awt.Color(255, 255, 255));
        chkDemoMode.setText("Chạy chế độ Demo (Dữ liệu mẫu, không cần SQL Server)");
        pnlForm.add(chkDemoMode);

        lblHint.setFont(new java.awt.Font("Segoe UI", 2, 11));
        lblHint.setText("Tài khoản mẫu: ql_studio / tv_minhanh / photo_duy / kt_linh (MK: Studio@123)");
        pnlForm.add(lblHint);

        getContentPane().add(pnlForm, java.awt.BorderLayout.CENTER);

        pnlActions.setBackground(new java.awt.Color(248, 250, 252));
        pnlActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 12));

        btnDbConfig.setBackground(new java.awt.Color(100, 116, 139));
        btnDbConfig.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnDbConfig.setForeground(new java.awt.Color(255, 255, 255));
        btnDbConfig.setText("Cấu hình DB");
        btnDbConfig.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDbConfigActionPerformed(evt);
            }
        });
        pnlActions.add(btnDbConfig);

        btnLogin.setBackground(new java.awt.Color(37, 99, 235));
        btnLogin.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnLogin.setForeground(new java.awt.Color(255, 255, 255));
        btnLogin.setText("Đăng nhập");
        btnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoginActionPerformed(evt);
            }
        });
        pnlActions.add(btnLogin);

        getContentPane().add(pnlActions, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void txtPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPasswordActionPerformed
        performLogin();
    }//GEN-LAST:event_txtPasswordActionPerformed

    private void btnDbConfigActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDbConfigActionPerformed
        new DbConfigDialog(this).setVisible(true);
    }//GEN-LAST:event_btnDbConfigActionPerformed

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        performLogin();
    }//GEN-LAST:event_btnLoginActionPerformed

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        DBConnection.setDemoMode(chkDemoMode.isSelected());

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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDbConfig;
    private javax.swing.JButton btnLogin;
    private javax.swing.JCheckBox chkDemoMode;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblHint;
    private javax.swing.JLabel lblPass;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblUser;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlBanner;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
