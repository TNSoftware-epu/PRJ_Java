package ui.panel;

import dao.BienBanDAO;
import dao.NhanVienDAO;
import dao.TaiKhoanDAO;
import model.BienBan;
import model.NhanVien;
import model.TaiKhoan;
import ui.UITheme;
import ui.dialog.PasswordConfirmDialog;
import util.FormatUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Phân hệ 2: Quản lý Nhân viên, Biên bản sự vụ & Thống kê nhân sự (có xuất CSV UTF-8 BOM).
 */
public class NhanVienPanel extends JPanel {

    private static final String[] CHUC_VU = {"Quản lý Studio", "NV tư vấn", "Thợ chụp chính", "Thợ phụ / Stylist", "Kế toán", "QL Thiết bị"};
    private static final String[] ROLES = {"QL Studio", "NV tư vấn", "Thợ chụp", "QL Thiết bị", "Kế toán"};

    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private final BienBanDAO bienBanDAO = new BienBanDAO();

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

    public NhanVienPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.CONTENT_BG);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setOpaque(false);
        JLabel lblTitle = new JLabel("Quản lý Nhân viên, Biên bản sự vụ & Thống kê");
        lblTitle.setFont(UITheme.FONT_TITLE);
        north.add(lblTitle, BorderLayout.NORTH);
        north.add(buildStatsBar(), BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.addTab("Hồ sơ Nhân viên", buildNhanVienTab());
        tabs.addTab("Biên bản sự vụ", buildBienBanTab());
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
        JButton btnDel = UITheme.createButton("Xóa NV", UITheme.DANGER);
        JButton btnCsv = UITheme.createButton("Xuất CSV", new Color(14, 116, 144));
        JButton btnReload = UITheme.createButton("Tải lại", UITheme.MUTED_TEXT);

        btnAdd.addActionListener(e -> openNhanVienDialog(null));
        btnEdit.addActionListener(e -> {
            NhanVien nv = getSelectedNhanVien();
            if (nv != null) openNhanVienDialog(nv);
        });
        btnDel.addActionListener(e -> deleteSelectedNhanVien());
        btnCsv.addActionListener(e -> exportStatsCsv());
        btnReload.addActionListener(e -> refreshAll());

        btns.add(btnAdd);
        btns.add(btnEdit);
        btns.add(btnDel);
        btns.add(btnCsv);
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
        Map<String, Long> st = nhanVienDAO.thongKeNhanVien();
        lblStatTongNV.setText(String.valueOf(st.get("tongNhanVien")));
        lblStatDangLam.setText(String.valueOf(st.get("dangLamViec")));
        lblStatNgayCong.setText(String.valueOf(st.get("tongNgayCong")));
        lblStatBienBan.setText(String.valueOf(st.get("tongBienBan")));
        lblStatBoiThuong.setText(FormatUtil.formatVnd(st.get("tongBoiThuong")));
    }

    /**
     * Xuất báo cáo thống kê nhân viên ra file CSV mã hóa UTF-8 có BOM để mở chuẩn tiếng Việt trên Excel.
     */
    private void exportStatsCsv() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Lưu báo cáo thống kê nhân viên (CSV UTF-8)");
        fc.setSelectedFile(new File("ThongKeNhanVien_" + LocalDate.now() + ".csv"));
        fc.setFileFilter(new FileNameExtensionFilter("CSV UTF-8 (*.csv)", "csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }
        List<NhanVien> nvList = nhanVienDAO.getAll();
        List<BienBan> bbList = bienBanDAO.getAll();
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            bw.write('\uFEFF'); // UTF-8 BOM cho Excel
            bw.write("MaNV,HoTen,ChucVu,SDT,NgayCong,TrangThai,SoBienBan,TongBoiThuong\n");
            for (NhanVien nv : nvList) {
                long soBB = bbList.stream().filter(b -> b.getMaNV().equalsIgnoreCase(nv.getMaNV())).count();
                long tongBT = bbList.stream().filter(b -> b.getMaNV().equalsIgnoreCase(nv.getMaNV())).mapToLong(BienBan::getChiPhiBoiThuong).sum();
                bw.write(String.format("\"%s\",\"%s\",\"%s\",\"%s\",%d,\"%s\",%d,%d\n",
                    nv.getMaNV(), nv.getHoTen(), nv.getChucVu(), nv.getSdt(),
                    nv.getNgayCong(), nv.getTrangThai(), soBB, tongBT));
            }
            JOptionPane.showMessageDialog(this, "Đã xuất báo cáo thống kê nhân viên thành công:\n" + file.getAbsolutePath(),
                "Xuất CSV thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi khi xuất file CSV: " + ex.getMessage(), "Lỗi xuất file", JOptionPane.ERROR_MESSAGE);
        }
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

    private void deleteSelectedNhanVien() {
        NhanVien nv = getSelectedNhanVien();
        if (nv == null) return;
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
