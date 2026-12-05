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
    private final JTable tblTaiKhoan = new JTable(tkModel);

    private final DefaultTableModel logModel = new DefaultTableModel(
        new String[]{"Mã Log", "Tài khoản", "Hành động", "Chi tiết", "Thời gian"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblLog = new JTable(logModel);

    public TaiKhoanPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.CONTENT_BG);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblTitle = new JLabel("Quản lý Tài khoản nhân viên & Phân quyền");
        lblTitle.setFont(UITheme.FONT_TITLE);
        add(lblTitle, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.addTab("Danh sách Tài khoản", buildAccountTab());
        tabs.addTab("Nhật ký hoạt động (Audit Log)", buildAuditLogTab());
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 1) {
                loadAuditLogs();
            }
        });
        add(tabs, BorderLayout.CENTER);

        loadTaiKhoan();
        loadAuditLogs();
    }

    private JPanel buildAccountTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchBox.setOpaque(false);
        JLabel lblSearch = new JLabel("Tìm kiếm:");
        lblSearch.setFont(UITheme.FONT_BOLD);
        JTextField txtSearch = new JTextField(22);
        txtSearch.setFont(UITheme.FONT_REGULAR);
        searchBox.add(lblSearch);
        searchBox.add(txtSearch);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnBar.setOpaque(false);
        JButton btnAdd = UITheme.createButton("+ Tạo tài khoản", UITheme.PRIMARY);
        JButton btnEdit = UITheme.createButton("Cập nhật TK", new Color(14, 116, 144));
        JButton btnRole = UITheme.createButton("Phân quyền", UITheme.SUCCESS);
        JButton btnToggle = UITheme.createButton("Khóa / Mở khóa", UITheme.WARNING);
        JButton btnReset = UITheme.createButton("Đặt lại MK", UITheme.DANGER);
        JButton btnRefresh = UITheme.createButton("Tải lại", UITheme.MUTED_TEXT);

        btnAdd.addActionListener(e -> openCreateAccountDialog());
        btnEdit.addActionListener(e -> openUpdateAccountDialog());
        btnRole.addActionListener(e -> openChangeRoleDialog());
        btnToggle.addActionListener(e -> toggleAccountStatus());
        btnReset.addActionListener(e -> openResetPasswordDialog());
        btnRefresh.addActionListener(e -> { loadTaiKhoan(); loadAuditLogs(); });

        btnBar.add(btnAdd);
        btnBar.add(btnEdit);
        btnBar.add(btnRole);
        btnBar.add(btnToggle);
        btnBar.add(btnReset);
        btnBar.add(btnRefresh);

        topBar.add(searchBox, BorderLayout.WEST);
        topBar.add(btnBar, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        UITheme.styleTable(tblTaiKhoan);
        UITheme.attachSearchFilter(tblTaiKhoan, tkModel, txtSearch);
        panel.add(new JScrollPane(tblTaiKhoan), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAuditLogTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchBox.setOpaque(false);
        JLabel lblSearch = new JLabel("Lọc nhật ký:");
        lblSearch.setFont(UITheme.FONT_BOLD);
        JTextField txtLogSearch = new JTextField(24);
        txtLogSearch.setFont(UITheme.FONT_REGULAR);
        searchBox.add(lblSearch);
        searchBox.add(txtLogSearch);

        JButton btnRefresh = UITheme.createButton("Làm mới nhật ký", UITheme.PRIMARY);
        btnRefresh.addActionListener(e -> loadAuditLogs());

        topBar.add(searchBox, BorderLayout.WEST);
        topBar.add(btnRefresh, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        UITheme.styleTable(tblLog);
        UITheme.attachSearchFilter(tblLog, logModel, txtLogSearch);
        panel.add(new JScrollPane(tblLog), BorderLayout.CENTER);
        return panel;
    }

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
}
