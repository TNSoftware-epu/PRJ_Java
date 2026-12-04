package ui.panel;

import dao.BienBanDAO;
import dao.DonNghiPhepDAO;
import dao.NhanVienDAO;
import dao.TaiKhoanDAO;
import model.BienBan;
import model.DonNghiPhep;
import model.NhanVien;
import model.TaiKhoan;
import ui.UITheme;
import ui.dialog.PasswordConfirmDialog;
import util.FormatUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Phân hệ 2: Quản lý Nhân viên, Chấm công, Biên bản sự vụ, Đơn nghỉ phép & Thống kê nhân sự.
 */
public class NhanVienPanel extends JPanel {

    private static final String[] CHUC_VU = {"Quản lý Studio", "NV tư vấn", "Thợ chụp chính", "Thợ phụ / Stylist", "Kế toán", "QL Thiết bị"};
    private static final String[] ROLES = {"QL Studio", "NV tư vấn", "Thợ chụp", "QL Thiết bị", "Kế toán"};

    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private final BienBanDAO bienBanDAO = new BienBanDAO();
    private final DonNghiPhepDAO nghiPhepDAO = new DonNghiPhepDAO();

    // Thẻ thống kê nhân viên
    private final JLabel lblStatTongNV = new JLabel("0");
    private final JLabel lblStatDangLam = new JLabel("0");
    private final JLabel lblStatNgayCong = new JLabel("0");
    private final JLabel lblStatBienBan = new JLabel("0");
    private final JLabel lblStatBoiThuong = new JLabel("0 đ");

    private final DefaultTableModel nvModel = new DefaultTableModel(
        new String[]{"Mã NV", "Họ tên", "Chức vụ", "SĐT", "Ngày công", "Trạng thái"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblNV = new JTable(nvModel);

    private final DefaultTableModel bbModel = new DefaultTableModel(
        new String[]{"Mã BB", "Mã NV", "Họ tên NV", "Nội dung sự vụ", "Chi phí bồi thường", "Ngày lập"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblBB = new JTable(bbModel);

    private final DefaultTableModel npModel = new DefaultTableModel(
        new String[]{"Mã đơn", "Mã NV", "Họ tên NV", "Từ ngày", "Đến ngày", "Lý do", "Trạng thái"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblNP = new JTable(npModel);

    public NhanVienPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.CONTENT_BG);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        // Header + Khu vực Thống kê nhân viên
        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setOpaque(false);
        JLabel lblTitle = new JLabel("Quản lý Nhân viên, Chấm công, Biên bản & Nghỉ phép");
        lblTitle.setFont(UITheme.FONT_TITLE);
        north.add(lblTitle, BorderLayout.NORTH);
        north.add(buildStatsBar(), BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.addTab("Hồ sơ Nhân viên & Chấm công", buildNhanVienTab());
        tabs.addTab("Biên bản sự vụ", buildBienBanTab());
        tabs.addTab("Đơn nghỉ phép", buildNghiPhepTab());
        add(tabs, BorderLayout.CENTER);

        refreshAll();
    }

    private JPanel buildStatsBar() {
        JPanel bar = new JPanel(new GridLayout(1, 5, 10, 0));
        bar.setOpaque(false);
        bar.add(createStatCard("Tổng nhân viên", lblStatTongNV, UITheme.PRIMARY));
        bar.add(createStatCard("Đang làm việc", lblStatDangLam, UITheme.SUCCESS));
        bar.add(createStatCard("Tổng ngày công", lblStatNgayCong, new Color(14, 116, 144)));
        bar.add(createStatCard("Số biên bản", lblStatBienBan, UITheme.WARNING));
        bar.add(createStatCard("Tổng bồi thường", lblStatBoiThuong, UITheme.DANGER));
        return bar;
    }

    private JPanel createStatCard(String label, JLabel valueLbl, Color accent) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
            new EmptyBorder(10, 12, 10, 12)
        ));
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.MUTED_TEXT);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 17));
        valueLbl.setForeground(new Color(15, 23, 42));
        card.add(l, BorderLayout.NORTH);
        card.add(valueLbl, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildNhanVienTab() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        search.setOpaque(false);
        JTextField txtSearch = new JTextField(20);
        search.add(new JLabel("Tìm kiếm:"));
        search.add(txtSearch);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton btnAdd = UITheme.createButton("+ Thêm NV", UITheme.PRIMARY);
        JButton btnEdit = UITheme.createButton("Sửa NV", UITheme.SUCCESS);
        JButton btnCong = UITheme.createButton("Điều chỉnh công", UITheme.WARNING);
        JButton btnDel = UITheme.createButton("Xóa NV", UITheme.DANGER);
        JButton btnReload = UITheme.createButton("Tải lại", UITheme.MUTED_TEXT);

        btnAdd.addActionListener(e -> openNhanVienDialog(null));
        btnEdit.addActionListener(e -> {
            NhanVien nv = getSelectedNhanVien();
            if (nv != null) openNhanVienDialog(nv);
        });
        btnCong.addActionListener(e -> openChamCongDialog());
        btnDel.addActionListener(e -> deleteSelectedNhanVien());
        btnReload.addActionListener(e -> refreshAll());

        btns.add(btnAdd);
        btns.add(btnEdit);
        btns.add(btnCong);
        btns.add(btnDel);
        btns.add(btnReload);

        top.add(search, BorderLayout.WEST);
        top.add(btns, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        UITheme.styleTable(tblNV);
        UITheme.attachSearchFilter(tblNV, nvModel, txtSearch);
        p.add(new JScrollPane(tblNV), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildBienBanTab() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        search.setOpaque(false);
        JTextField txtSearch = new JTextField(22);
        search.add(new JLabel("Tìm biên bản:"));
        search.add(txtSearch);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton btnAdd = UITheme.createButton("+ Lập biên bản", UITheme.PRIMARY);
        JButton btnDel = UITheme.createButton("Xóa biên bản", UITheme.DANGER);
        btnAdd.addActionListener(e -> openBienBanDialog());
        btnDel.addActionListener(e -> deleteSelectedBienBan());
        btns.add(btnAdd);
        btns.add(btnDel);

        top.add(search, BorderLayout.WEST);
        top.add(btns, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        UITheme.styleTable(tblBB);
        UITheme.attachSearchFilter(tblBB, bbModel, txtSearch);
        p.add(new JScrollPane(tblBB), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildNghiPhepTab() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        search.setOpaque(false);
        JTextField txtSearch = new JTextField(20);
        search.add(new JLabel("Tìm đơn nghỉ phép:"));
        search.add(txtSearch);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton btnAdd = UITheme.createButton("+ Tạo đơn", UITheme.PRIMARY);
        JButton btnApprove = UITheme.createButton("Duyệt đơn", UITheme.SUCCESS);
        JButton btnReject = UITheme.createButton("Từ chối", UITheme.WARNING);
        JButton btnDel = UITheme.createButton("Xóa đơn", UITheme.DANGER);

        btnAdd.addActionListener(e -> openNghiPhepDialog());
        btnApprove.addActionListener(e -> processNghiPhep("Đã duyệt"));
        btnReject.addActionListener(e -> processNghiPhep("Từ chối"));
        btnDel.addActionListener(e -> deleteSelectedNghiPhep());

        btns.add(btnAdd);
        btns.add(btnApprove);
        btns.add(btnReject);
        btns.add(btnDel);

        top.add(search, BorderLayout.WEST);
        top.add(btns, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        UITheme.styleTable(tblNP);
        UITheme.attachSearchFilter(tblNP, npModel, txtSearch);
        p.add(new JScrollPane(tblNP), BorderLayout.CENTER);
        return p;
    }

    public void refreshAll() {
        nvModel.setRowCount(0);
        for (NhanVien nv : nhanVienDAO.getAll()) {
            nvModel.addRow(new Object[]{nv.getMaNV(), nv.getHoTen(), nv.getChucVu(), nv.getSdt(), nv.getNgayCong(), nv.getTrangThai()});
        }
        bbModel.setRowCount(0);
        for (BienBan bb : bienBanDAO.getAll()) {
            bbModel.addRow(new Object[]{
                bb.getMaBienBan(), bb.getMaNV(), bb.getHoTenNV(),
                bb.getNoiDungSuVu(), FormatUtil.formatVnd(bb.getChiPhiBoiThuong()), FormatUtil.formatDate(bb.getNgayLap())
            });
        }
        npModel.setRowCount(0);
        for (DonNghiPhep d : nghiPhepDAO.getAll()) {
            npModel.addRow(new Object[]{
                d.getMaDon(), d.getMaNV(), d.getHoTenNV(),
                FormatUtil.formatDate(d.getTuNgay()), FormatUtil.formatDate(d.getDenNgay()), d.getLyDo(), d.getTrangThai()
            });
        }
        Map<String, Long> st = nhanVienDAO.thongKeNhanVien();
        lblStatTongNV.setText(String.valueOf(st.get("tongNhanVien")));
        lblStatDangLam.setText(String.valueOf(st.get("dangLamViec")));
        lblStatNgayCong.setText(String.valueOf(st.get("tongNgayCong")));
        lblStatBienBan.setText(String.valueOf(st.get("tongBienBan")));
        lblStatBoiThuong.setText(FormatUtil.formatVnd(st.get("tongBoiThuong")));
    }

    private NhanVien getSelectedNhanVien() {
        int vr = tblNV.getSelectedRow();
        if (vr < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một nhân viên trong bảng.", "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int r = tblNV.convertRowIndexToModel(vr);
        return new NhanVien(
            (String) nvModel.getValueAt(r, 0),
            (String) nvModel.getValueAt(r, 1),
            (String) nvModel.getValueAt(r, 2),
            (String) nvModel.getValueAt(r, 3),
            (Integer) nvModel.getValueAt(r, 4),
            (String) nvModel.getValueAt(r, 5)
        );
    }

    private void openNhanVienDialog(NhanVien editing) {
        boolean isNew = (editing == null);
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, isNew ? "Thêm nhân viên mới" : "Cập nhật thông tin nhân viên", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JTextField txtMa = new JTextField(isNew ? "NV0" + (nvModel.getRowCount() + 1) : editing.getMaNV(), 20);
        txtMa.setEditable(isNew);
        JTextField txtTen = new JTextField(isNew ? "" : editing.getHoTen(), 20);
        JComboBox<String> cboChucVu = new JComboBox<>(CHUC_VU);
        if (!isNew) cboChucVu.setSelectedItem(editing.getChucVu());
        JTextField txtSdt = new JTextField(isNew ? "" : editing.getSdt(), 20);
        JSpinner spnCong = new JSpinner(new SpinnerNumberModel(isNew ? 0 : editing.getNgayCong(), 0, 31, 1));
        JComboBox<String> cboTrangThai = new JComboBox<>(new String[]{"Đang làm việc", "Tạm nghỉ", "Đã nghỉ việc"});
        if (!isNew) cboTrangThai.setSelectedItem(editing.getTrangThai());

        // Tùy chọn tạo kèm tài khoản khi thêm mới nhân viên
        JCheckBox chkCreateAcc = new JCheckBox("Tạo kèm tài khoản đăng nhập cho nhân viên này");
        chkCreateAcc.setBackground(Color.WHITE);
        JTextField txtMaTK = new JTextField("TK0" + (taiKhoanDAO.getAll().size() + 1), 18);
        JTextField txtUser = new JTextField(18);
        JPasswordField txtPass = new JPasswordField("Studio@123", 18);
        JComboBox<String> cboRole = new JComboBox<>(ROLES);

        JPanel accPanel = new JPanel(new GridBagLayout());
        accPanel.setBackground(UITheme.CONTENT_BG);
        accPanel.setBorder(BorderFactory.createTitledBorder("Thông tin tài khoản đi kèm"));
        GridBagConstraints ag = new GridBagConstraints();
        ag.insets = new Insets(4, 6, 4, 6);
        ag.anchor = GridBagConstraints.WEST;
        addFormRow(accPanel, ag, 0, "Mã TK:", txtMaTK);
        addFormRow(accPanel, ag, 1, "Tên đăng nhập:", txtUser);
        addFormRow(accPanel, ag, 2, "Mật khẩu:", txtPass);
        addFormRow(accPanel, ag, 3, "Vai trò:", cboRole);
        accPanel.setVisible(false);

        chkCreateAcc.addActionListener(e -> {
            accPanel.setVisible(chkCreateAcc.isSelected());
            dlg.pack();
        });

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        addFormRow(form, g, 0, "Mã nhân viên:", txtMa);
        addFormRow(form, g, 1, "Họ tên:", txtTen);
        addFormRow(form, g, 2, "Chức vụ:", cboChucVu);
        addFormRow(form, g, 3, "Số điện thoại:", txtSdt);
        addFormRow(form, g, 4, "Ngày công:", spnCong);
        addFormRow(form, g, 5, "Trạng thái:", cboTrangThai);

        if (isNew) {
            g.gridx = 0; g.gridy = 6; g.gridwidth = 2; g.fill = GridBagConstraints.HORIZONTAL;
            form.add(chkCreateAcc, g);
            g.gridy = 7;
            form.add(accPanel, g);
        }

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btns.setBackground(UITheme.CONTENT_BG);
        JButton btnCancel = UITheme.createButton("Hủy", UITheme.MUTED_TEXT);
        JButton btnSave = UITheme.createButton(isNew ? "Lưu nhân viên" : "Cập nhật", UITheme.PRIMARY);
        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            try {
                NhanVien nv = new NhanVien(
                    txtMa.getText().trim(),
                    txtTen.getText().trim(),
                    (String) cboChucVu.getSelectedItem(),
                    txtSdt.getText().trim(),
                    (Integer) spnCong.getValue(),
                    (String) cboTrangThai.getSelectedItem()
                );
                if (isNew) {
                    nhanVienDAO.insert(nv);
                    if (chkCreateAcc.isSelected()) {
                        TaiKhoan tk = new TaiKhoan(
                            txtMaTK.getText().trim(), nv.getMaNV(), nv.getHoTen(),
                            txtUser.getText().trim(), "", (String) cboRole.getSelectedItem(), "Hoạt động"
                        );
                        taiKhoanDAO.taoTaiKhoan(tk, new String(txtPass.getPassword()));
                    }
                } else {
                    nhanVienDAO.update(nv);
                }
                refreshAll();
                JOptionPane.showMessageDialog(dlg, isNew ? "Thêm nhân viên thành công!" : "Cập nhật nhân viên thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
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

    private void openChamCongDialog() {
        NhanVien nv = getSelectedNhanVien();
        if (nv == null) return;

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Điều chỉnh chấm công — " + nv.getHoTen(), Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JSpinner spnCong = new JSpinner(new SpinnerNumberModel(nv.getNgayCong(), 0, 31, 1));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;
        addFormRow(form, g, 0, "Nhân viên:", new JLabel(nv.getMaNV() + " - " + nv.getHoTen()));
        addFormRow(form, g, 1, "Số ngày công mới (0–31):", spnCong);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btns.setBackground(UITheme.CONTENT_BG);
        JButton btnCancel = UITheme.createButton("Hủy", UITheme.MUTED_TEXT);
        JButton btnSave = UITheme.createButton("Lưu chấm công", UITheme.WARNING);
        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            try {
                nhanVienDAO.dieuChinhNgayCong(nv.getMaNV(), (Integer) spnCong.getValue());
                refreshAll();
                JOptionPane.showMessageDialog(dlg, "Cập nhật ngày công thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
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

    private void deleteSelectedNhanVien() {
        NhanVien nv = getSelectedNhanVien();
        if (nv == null) return;
        // Luật nghiệp vụ bắt buộc: Xác thực lại mật khẩu QL Studio trước khi xóa nhân viên
        boolean ok = PasswordConfirmDialog.confirm(this, "Xóa hồ sơ nhân viên: <b>" + nv.getMaNV() + " - " + nv.getHoTen() + "</b>");
        if (!ok) return;

        try {
            nhanVienDAO.delete(nv.getMaNV());
            refreshAll();
            JOptionPane.showMessageDialog(this, "Đã xóa nhân viên '" + nv.getHoTen() + "' thành công.", "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể xóa nhân viên", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openBienBanDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Lập biên bản sự vụ nhân viên", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JTextField txtMa = new JTextField("BB0" + (bbModel.getRowCount() + 1), 20);
        List<NhanVien> nvList = nhanVienDAO.getAll();
        JComboBox<NhanVien> cboNV = new JComboBox<>(nvList.toArray(new NhanVien[0]));
        JTextArea txtNoiDung = new JTextArea(3, 22);
        txtNoiDung.setLineWrap(true);
        txtNoiDung.setWrapStyleWord(true);
        JSpinner spnChiPhi = new JSpinner(new SpinnerNumberModel(0L, 0L, 100_000_000L, 50_000L));
        JTextField txtNgay = new JTextField(LocalDate.now().toString(), 20);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        addFormRow(form, g, 0, "Mã biên bản:", txtMa);
        addFormRow(form, g, 1, "Nhân viên liên quan:", cboNV);
        addFormRow(form, g, 2, "Nội dung sự vụ:", new JScrollPane(txtNoiDung));
        addFormRow(form, g, 3, "Chi phí bồi thường (VNĐ):", spnChiPhi);
        addFormRow(form, g, 4, "Ngày lập (YYYY-MM-DD):", txtNgay);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btns.setBackground(UITheme.CONTENT_BG);
        JButton btnCancel = UITheme.createButton("Hủy", UITheme.MUTED_TEXT);
        JButton btnSave = UITheme.createButton("Lưu biên bản", UITheme.PRIMARY);
        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            try {
                NhanVien nv = (NhanVien) cboNV.getSelectedItem();
                LocalDate ngay = LocalDate.parse(txtNgay.getText().trim());
                long phi = ((Number) spnChiPhi.getValue()).longValue();
                bienBanDAO.insert(new BienBan(txtMa.getText().trim(), nv.getMaNV(), nv.getHoTen(), txtNoiDung.getText().trim(), phi, ngay));
                refreshAll();
                JOptionPane.showMessageDialog(dlg, "Lập biên bản sự vụ thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Lỗi: " + ex.getMessage(), "Không thể lưu biên bản", JOptionPane.ERROR_MESSAGE);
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

    private void deleteSelectedBienBan() {
        int vr = tblBB.getSelectedRow();
        if (vr < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một biên bản để xóa.", "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maBB = (String) bbModel.getValueAt(tblBB.convertRowIndexToModel(vr), 0);
        if (JOptionPane.showConfirmDialog(this, "Xóa biên bản '" + maBB + "'?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        bienBanDAO.delete(maBB);
        refreshAll();
    }

    private void openNghiPhepDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Tạo đơn nghỉ phép", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JTextField txtMa = new JTextField("NP0" + (npModel.getRowCount() + 1), 20);
        List<NhanVien> nvList = nhanVienDAO.getAll();
        JComboBox<NhanVien> cboNV = new JComboBox<>(nvList.toArray(new NhanVien[0]));
        JTextField txtTu = new JTextField(LocalDate.now().toString(), 20);
        JTextField txtDen = new JTextField(LocalDate.now().plusDays(1).toString(), 20);
        JTextField txtLyDo = new JTextField(20);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        addFormRow(form, g, 0, "Mã đơn:", txtMa);
        addFormRow(form, g, 1, "Nhân viên:", cboNV);
        addFormRow(form, g, 2, "Từ ngày (YYYY-MM-DD):", txtTu);
        addFormRow(form, g, 3, "Đến ngày (YYYY-MM-DD):", txtDen);
        addFormRow(form, g, 4, "Lý do nghỉ:", txtLyDo);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btns.setBackground(UITheme.CONTENT_BG);
        JButton btnCancel = UITheme.createButton("Hủy", UITheme.MUTED_TEXT);
        JButton btnSave = UITheme.createButton("Tạo đơn", UITheme.PRIMARY);
        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            try {
                NhanVien nv = (NhanVien) cboNV.getSelectedItem();
                nghiPhepDAO.insert(new DonNghiPhep(
                    txtMa.getText().trim(), nv.getMaNV(), nv.getHoTen(),
                    LocalDate.parse(txtTu.getText().trim()),
                    LocalDate.parse(txtDen.getText().trim()),
                    txtLyDo.getText().trim(), "Chờ duyệt"
                ));
                refreshAll();
                JOptionPane.showMessageDialog(dlg, "Tạo đơn nghỉ phép thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Lỗi: " + ex.getMessage(), "Không thể tạo đơn", JOptionPane.ERROR_MESSAGE);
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

    private void processNghiPhep(String trangThaiMoi) {
        int vr = tblNP.getSelectedRow();
        if (vr < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một đơn nghỉ phép.", "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maDon = (String) npModel.getValueAt(tblNP.convertRowIndexToModel(vr), 0);
        nghiPhepDAO.duyetDon(maDon, trangThaiMoi);
        refreshAll();
        JOptionPane.showMessageDialog(this, "Đã chuyển trạng thái đơn '" + maDon + "' sang '" + trangThaiMoi + "'.", "Thành công", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedNghiPhep() {
        int vr = tblNP.getSelectedRow();
        if (vr < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một đơn nghỉ phép để xóa.", "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maDon = (String) npModel.getValueAt(tblNP.convertRowIndexToModel(vr), 0);
        if (JOptionPane.showConfirmDialog(this, "Xóa đơn nghỉ phép '" + maDon + "'?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        nghiPhepDAO.delete(maDon);
        refreshAll();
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
