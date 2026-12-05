package ui.panel;

import dao.AuditLogDAO;
import dao.NhanVienDAO;
import dao.TaiKhoanDAO;
import model.AuditLog;
import model.NhanVien;
import model.TaiKhoan;
import ui.UITheme;
import util.FormatUtil;
import util.PasswordUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Phân hệ 1: Quản lý Tài khoản nhân viên, Phân quyền RBAC, Đặt lại mật khẩu & Audit Log.
 */
public class TaiKhoanPanel extends JPanel {

    private static final String[] ROLES = {"QL Studio", "NV tư vấn", "Thợ chụp", "QL Thiết bị", "Kế toán"};

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    private final DefaultTableModel tkModel = new DefaultTableModel(
        new String[]{"Mã TK", "Mã NV", "Họ tên NV", "Tên đăng nhập", "Vai trò", "Trạng thái"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    private final DefaultTableModel logModel = new DefaultTableModel(
        new String[]{"Mã Log", "Tài khoản", "Hành động", "Chi tiết", "Thời gian"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public TaiKhoanPanel() {
        initComponents();
        postInit();
    }

    private void postInit() {
        setBorder(new EmptyBorder(18, 20, 18, 20));
        pnlAccountTab.setBorder(new EmptyBorder(12, 12, 12, 12));
        pnlLogTab.setBorder(new EmptyBorder(12, 12, 12, 12));
        for (JButton b : new JButton[]{btnAdd, btnEdit, btnRole, btnToggle, btnReset, btnRefresh, btnLogRefresh}) {
            b.setFocusPainted(false);
            b.setOpaque(true);
            b.setBorderPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        tblTaiKhoan.setModel(tkModel);
        UITheme.styleTable(tblTaiKhoan);
        UITheme.attachSearchFilter(tblTaiKhoan, tkModel, txtSearch);

        tblLog.setModel(logModel);
        UITheme.styleTable(tblLog);
        UITheme.attachSearchFilter(tblLog, logModel, txtLogSearch);

        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 1) {
                loadAuditLogs();
            }
        });
        loadTaiKhoan();
        loadAuditLogs();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        tabbedPane = new javax.swing.JTabbedPane();
        pnlAccountTab = new javax.swing.JPanel();
        pnlTkTop = new javax.swing.JPanel();
        pnlTkSearch = new javax.swing.JPanel();
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        pnlTkButtons = new javax.swing.JPanel();
        btnAdd = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnRole = new javax.swing.JButton();
        btnToggle = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        scrollTk = new javax.swing.JScrollPane();
        tblTaiKhoan = new javax.swing.JTable();
        pnlLogTab = new javax.swing.JPanel();
        pnlLogTop = new javax.swing.JPanel();
        pnlLogSearch = new javax.swing.JPanel();
        lblLogSearch = new javax.swing.JLabel();
        txtLogSearch = new javax.swing.JTextField();
        btnLogRefresh = new javax.swing.JButton();
        scrollLog = new javax.swing.JScrollPane();
        tblLog = new javax.swing.JTable();

        setBackground(new java.awt.Color(248, 250, 252));
        setLayout(new java.awt.BorderLayout(12, 12));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Quản lý Tài khoản nhân viên & Phân quyền");
        add(lblTitle, java.awt.BorderLayout.NORTH);

        tabbedPane.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N

        pnlAccountTab.setBackground(new java.awt.Color(255, 255, 255));
        pnlAccountTab.setLayout(new java.awt.BorderLayout(10, 10));

        pnlTkTop.setOpaque(false);
        pnlTkTop.setLayout(new java.awt.BorderLayout());

        pnlTkSearch.setOpaque(false);
        pnlTkSearch.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblSearch.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblSearch.setText("Tìm kiếm:");
        pnlTkSearch.add(lblSearch);

        txtSearch.setColumns(20);
        pnlTkSearch.add(txtSearch);

        pnlTkTop.add(pnlTkSearch, java.awt.BorderLayout.WEST);

        pnlTkButtons.setOpaque(false);
        pnlTkButtons.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 6, 5));

        btnAdd.setBackground(new java.awt.Color(37, 99, 235));
        btnAdd.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setText("+ Tạo tài khoản");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        pnlTkButtons.add(btnAdd);

        btnEdit.setBackground(new java.awt.Color(14, 116, 144));
        btnEdit.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnEdit.setForeground(new java.awt.Color(255, 255, 255));
        btnEdit.setText("Cập nhật TK");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });
        pnlTkButtons.add(btnEdit);

        btnRole.setBackground(new java.awt.Color(22, 163, 74));
        btnRole.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnRole.setForeground(new java.awt.Color(255, 255, 255));
        btnRole.setText("Phân quyền");
        btnRole.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRoleActionPerformed(evt);
            }
        });
        pnlTkButtons.add(btnRole);

        btnToggle.setBackground(new java.awt.Color(217, 119, 6));
        btnToggle.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnToggle.setForeground(new java.awt.Color(255, 255, 255));
        btnToggle.setText("Khóa / Mở khóa");
        btnToggle.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnToggleActionPerformed(evt);
            }
        });
        pnlTkButtons.add(btnToggle);

        btnReset.setBackground(new java.awt.Color(220, 38, 38));
        btnReset.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnReset.setForeground(new java.awt.Color(255, 255, 255));
        btnReset.setText("Đặt lại MK");
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });
        pnlTkButtons.add(btnReset);

        btnRefresh.setBackground(new java.awt.Color(100, 116, 139));
        btnRefresh.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(255, 255, 255));
        btnRefresh.setText("Tải lại");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        pnlTkButtons.add(btnRefresh);

        pnlTkTop.add(pnlTkButtons, java.awt.BorderLayout.EAST);

        pnlAccountTab.add(pnlTkTop, java.awt.BorderLayout.NORTH);

        tblTaiKhoan.setRowHeight(30);
        scrollTk.setViewportView(tblTaiKhoan);

        pnlAccountTab.add(scrollTk, java.awt.BorderLayout.CENTER);

        tabbedPane.addTab("Danh sách Tài khoản", pnlAccountTab);

        pnlLogTab.setBackground(new java.awt.Color(255, 255, 255));
        pnlLogTab.setLayout(new java.awt.BorderLayout(10, 10));

        pnlLogTop.setOpaque(false);
        pnlLogTop.setLayout(new java.awt.BorderLayout());

        pnlLogSearch.setOpaque(false);
        pnlLogSearch.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblLogSearch.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblLogSearch.setText("Lọc nhật ký:");
        pnlLogSearch.add(lblLogSearch);

        txtLogSearch.setColumns(24);
        pnlLogSearch.add(txtLogSearch);

        pnlLogTop.add(pnlLogSearch, java.awt.BorderLayout.WEST);

        btnLogRefresh.setBackground(new java.awt.Color(37, 99, 235));
        btnLogRefresh.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLogRefresh.setForeground(new java.awt.Color(255, 255, 255));
        btnLogRefresh.setText("Làm mới nhật ký");
        btnLogRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogRefreshActionPerformed(evt);
            }
        });
        pnlLogTop.add(btnLogRefresh, java.awt.BorderLayout.EAST);

        pnlLogTab.add(pnlLogTop, java.awt.BorderLayout.NORTH);

        tblLog.setRowHeight(30);
        scrollLog.setViewportView(tblLog);

        pnlLogTab.add(scrollLog, java.awt.BorderLayout.CENTER);

        tabbedPane.addTab("Nhật ký hoạt động (Audit Log)", pnlLogTab);

        add(tabbedPane, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        openCreateAccountDialog();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        openUpdateAccountDialog();
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnRoleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRoleActionPerformed
        openChangeRoleDialog();
    }//GEN-LAST:event_btnRoleActionPerformed

    private void btnToggleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnToggleActionPerformed
        toggleAccountStatus();
    }//GEN-LAST:event_btnToggleActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        openResetPasswordDialog();
    }//GEN-LAST:event_btnResetActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        loadTaiKhoan();
        loadAuditLogs();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnLogRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogRefreshActionPerformed
        loadAuditLogs();
    }//GEN-LAST:event_btnLogRefreshActionPerformed

    public void loadTaiKhoan() {
        tkModel.setRowCount(0);
        for (TaiKhoan tk : taiKhoanDAO.getAll()) {
            tkModel.addRow(new Object[]{
                tk.getMaTK(), tk.getMaNV(), tk.getHoTenNV(),
                tk.getTenDangNhap(), tk.getVaiTro(), tk.getTrangThai()
            });
        }
    }

    public void loadAuditLogs() {
        logModel.setRowCount(0);
        for (AuditLog log : auditLogDAO.getAll()) {
            logModel.addRow(new Object[]{
                log.getMaLog(), log.getTenDangNhap(), log.getHanhDong(),
                log.getChiTiet(), FormatUtil.formatDateTime(log.getThoiGian())
            });
        }
    }

    private int getSelectedModelRow() {
        int viewRow = tblTaiKhoan.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một tài khoản trong bảng.", "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
        return tblTaiKhoan.convertRowIndexToModel(viewRow);
    }

    private void openCreateAccountDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Tạo tài khoản nhân viên mới", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JTextField txtMaTK = new JTextField("TK0" + (tkModel.getRowCount() + 1), 20);
        List<NhanVien> nvList = nhanVienDAO.getAll();
        JComboBox<NhanVien> cboNV = new JComboBox<>(nvList.toArray(new NhanVien[0]));
        JTextField txtUsername = new JTextField(20);
        JPasswordField txtPass = new JPasswordField(20);
        JComboBox<String> cboRole = new JComboBox<>(ROLES);
        JComboBox<String> cboStatus = new JComboBox<>(new String[]{"Hoạt động", "Bị khóa"});

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        addFormRow(form, g, 0, "Mã tài khoản:", txtMaTK);
        addFormRow(form, g, 1, "Nhân viên:", cboNV);
        addFormRow(form, g, 2, "Tên đăng nhập:", txtUsername);
        addFormRow(form, g, 3, "Mật khẩu:", txtPass);
        addFormRow(form, g, 4, "Vai trò (RBAC):", cboRole);
        addFormRow(form, g, 5, "Trạng thái:", cboStatus);

        g.gridx = 0; g.gridy = 6; g.gridwidth = 2;
        JLabel lblRule = new JLabel("<html><i>* " + PasswordUtil.getStrengthRuleMessage() + "</i></html>");
        lblRule.setFont(UITheme.FONT_SMALL);
        lblRule.setForeground(UITheme.MUTED_TEXT);
        form.add(lblRule, g);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btns.setBackground(UITheme.CONTENT_BG);
        JButton btnCancel = UITheme.createButton("Hủy", UITheme.MUTED_TEXT);
        JButton btnSave = UITheme.createButton("Tạo tài khoản", UITheme.PRIMARY);
        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            NhanVien selectedNV = (NhanVien) cboNV.getSelectedItem();
            if (selectedNV == null) {
                JOptionPane.showMessageDialog(dlg, "Chưa có nhân viên nào để cấp tài khoản.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                TaiKhoan tk = new TaiKhoan(
                    txtMaTK.getText().trim(),
                    selectedNV.getMaNV(),
                    selectedNV.getHoTen(),
                    txtUsername.getText().trim(),
                    "",
                    (String) cboRole.getSelectedItem(),
                    (String) cboStatus.getSelectedItem()
                );
                taiKhoanDAO.taoTaiKhoan(tk, new String(txtPass.getPassword()));
                loadTaiKhoan();
                loadAuditLogs();
                JOptionPane.showMessageDialog(dlg, "Tạo tài khoản thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Không thể tạo tài khoản", JOptionPane.ERROR_MESSAGE);
            }
        });
        btns.add(btnCancel);
        btns.add(btnSave);

        dlg.setLayout(new BorderLayout());
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btns, BorderLayout.SOUTH);
        dlg.pack();
        dlg.setLocationRelativeTo(owner);
        dlg.setVisible(true);
    }

    private void openUpdateAccountDialog() {
        int row = getSelectedModelRow();
        if (row < 0) return;
        String maTK = (String) tkModel.getValueAt(row, 0);
        String hoTen = (String) tkModel.getValueAt(row, 2);
        String username = (String) tkModel.getValueAt(row, 3);
        String currentRole = (String) tkModel.getValueAt(row, 4);
        String currentStatus = (String) tkModel.getValueAt(row, 5);

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Cập nhật thông tin tài khoản — " + maTK, Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JTextField txtUser = new JTextField(username, 20);
        txtUser.setEditable(false); // Không cho phép thay đổi tên đăng nhập (UC 2.2.1.3)
        JComboBox<String> cboRole = new JComboBox<>(ROLES);
        cboRole.setSelectedItem(currentRole);
        JComboBox<String> cboStatus = new JComboBox<>(new String[]{"Hoạt động", "Bị khóa"});
        cboStatus.setSelectedItem(currentStatus);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        addFormRow(form, g, 0, "Nhân viên:", new JLabel(maTK + " - " + hoTen));
        addFormRow(form, g, 1, "Tên đăng nhập (cố định):", txtUser);
        addFormRow(form, g, 2, "Vai trò (RBAC):", cboRole);
        addFormRow(form, g, 3, "Trạng thái:", cboStatus);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btns.setBackground(UITheme.CONTENT_BG);
        JButton btnCancel = UITheme.createButton("Hủy", UITheme.MUTED_TEXT);
        JButton btnSave = UITheme.createButton("Lưu thay đổi", UITheme.PRIMARY);
        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            try {
                taiKhoanDAO.capNhatTaiKhoan(maTK, (String) cboRole.getSelectedItem(), (String) cboStatus.getSelectedItem());
                loadTaiKhoan();
                loadAuditLogs();
                JOptionPane.showMessageDialog(dlg, "Cập nhật thông tin tài khoản thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Không thể cập nhật", JOptionPane.ERROR_MESSAGE);
            }
        });
        btns.add(btnCancel);
        btns.add(btnSave);

        dlg.setLayout(new BorderLayout());
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btns, BorderLayout.SOUTH);
        dlg.pack();
        dlg.setLocationRelativeTo(owner);
        dlg.setVisible(true);
    }

    private void openChangeRoleDialog() {
        int row = getSelectedModelRow();
        if (row < 0) return;
        String maTK = (String) tkModel.getValueAt(row, 0);
        String username = (String) tkModel.getValueAt(row, 3);
        String currentRole = (String) tkModel.getValueAt(row, 4);

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Cấp phát / Thu hồi quyền hạn (RBAC)", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JComboBox<String> cboRole = new JComboBox<>(ROLES);
        cboRole.setSelectedItem(currentRole);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        addFormRow(form, g, 0, "Tài khoản:", new JLabel(maTK + " (" + username + ")"));
        addFormRow(form, g, 1, "Vai trò mới:", cboRole);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btns.setBackground(UITheme.CONTENT_BG);
        JButton btnCancel = UITheme.createButton("Hủy", UITheme.MUTED_TEXT);
        JButton btnSave = UITheme.createButton("Cập nhật quyền", UITheme.SUCCESS);
        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            try {
                taiKhoanDAO.capNhatVaiTro(maTK, (String) cboRole.getSelectedItem());
                loadTaiKhoan();
                loadAuditLogs();
                JOptionPane.showMessageDialog(dlg, "Cập nhật vai trò RBAC thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
        btns.add(btnCancel);
        btns.add(btnSave);

        dlg.setLayout(new BorderLayout());
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btns, BorderLayout.SOUTH);
        dlg.pack();
        dlg.setLocationRelativeTo(owner);
        dlg.setVisible(true);
    }

    private void toggleAccountStatus() {
        int row = getSelectedModelRow();
        if (row < 0) return;
        String maTK = (String) tkModel.getValueAt(row, 0);
        String username = (String) tkModel.getValueAt(row, 3);
        String currentStatus = (String) tkModel.getValueAt(row, 5);
        String nextStatus = "Hoạt động".equalsIgnoreCase(currentStatus) ? "Bị khóa" : "Hoạt động";

        int confirm = JOptionPane.showConfirmDialog(this,
            "Chuyển trạng thái tài khoản '" + username + "' sang '" + nextStatus + "'?",
            "Xác nhận đổi trạng thái", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            taiKhoanDAO.capNhatTrangThai(maTK, nextStatus);
            loadTaiKhoan();
            loadAuditLogs();
            JOptionPane.showMessageDialog(this, "Đã cập nhật trạng thái tài khoản thành '" + nextStatus + "'.", "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể thực hiện", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openResetPasswordDialog() {
        int row = getSelectedModelRow();
        if (row < 0) return;
        String maTK = (String) tkModel.getValueAt(row, 0);
        String username = (String) tkModel.getValueAt(row, 3);

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Đặt lại mật khẩu — " + username, Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JPasswordField txtNewPass = new JPasswordField(20);
        JPasswordField txtConfirm = new JPasswordField(20);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        addFormRow(form, g, 0, "Mật khẩu mới:", txtNewPass);
        addFormRow(form, g, 1, "Nhập lại mật khẩu:", txtConfirm);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 2;
        JLabel lblRule = new JLabel("<html><i>* " + PasswordUtil.getStrengthRuleMessage() + "</i></html>");
        lblRule.setFont(UITheme.FONT_SMALL);
        lblRule.setForeground(UITheme.MUTED_TEXT);
        form.add(lblRule, g);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btns.setBackground(UITheme.CONTENT_BG);
        JButton btnCancel = UITheme.createButton("Hủy", UITheme.MUTED_TEXT);
        JButton btnSave = UITheme.createButton("Đặt lại mật khẩu", UITheme.DANGER);
        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            String p1 = new String(txtNewPass.getPassword());
            String p2 = new String(txtConfirm.getPassword());
            if (!p1.equals(p2)) {
                JOptionPane.showMessageDialog(dlg, "Mật khẩu nhập lại không khớp!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                taiKhoanDAO.datLaiMatKhau(maTK, p1);
                loadAuditLogs();
                JOptionPane.showMessageDialog(dlg, "Đặt lại mật khẩu cho '" + username + "' thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Mật khẩu không hợp lệ", JOptionPane.ERROR_MESSAGE);
            }
        });
        btns.add(btnCancel);
        btns.add(btnSave);

        dlg.setLayout(new BorderLayout());
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btns, BorderLayout.SOUTH);
        dlg.pack();
        dlg.setLocationRelativeTo(owner);
        dlg.setVisible(true);
    }

    private void addFormRow(JPanel panel, GridBagConstraints g, int row, String label, JComponent comp) {
        g.gridwidth = 1;
        g.gridx = 0; g.gridy = row; g.fill = GridBagConstraints.NONE; g.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_BOLD);
        panel.add(lbl, g);

        g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        comp.setFont(UITheme.FONT_REGULAR);
        panel.add(comp, g);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnLogRefresh;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnRole;
    private javax.swing.JButton btnToggle;
    private javax.swing.JLabel lblLogSearch;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlAccountTab;
    private javax.swing.JPanel pnlLogSearch;
    private javax.swing.JPanel pnlLogTab;
    private javax.swing.JPanel pnlLogTop;
    private javax.swing.JPanel pnlTkButtons;
    private javax.swing.JPanel pnlTkSearch;
    private javax.swing.JPanel pnlTkTop;
    private javax.swing.JScrollPane scrollLog;
    private javax.swing.JScrollPane scrollTk;
    private javax.swing.JTabbedPane tabbedPane;
    private javax.swing.JTable tblLog;
    private javax.swing.JTable tblTaiKhoan;
    private javax.swing.JTextField txtLogSearch;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
