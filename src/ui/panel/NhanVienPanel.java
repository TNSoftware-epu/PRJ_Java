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

    private final DefaultTableModel nvModel = new DefaultTableModel(
        new String[]{"Mã NV", "Họ tên", "CCCD", "Chức vụ", "SĐT", "Ngày công", "Trạng thái"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    private final DefaultTableModel bbModel = new DefaultTableModel(
        new String[]{"Mã BB", "Mã NV", "Họ tên NV", "Nội dung sự vụ", "Chi phí bồi thường", "Ngày lập"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public NhanVienPanel() {
        initComponents();
        postInit();
    }

    private void postInit() {
        setBorder(new EmptyBorder(18, 20, 18, 20));
        styleStatCard(cardTongNV, lblT1, UITheme.PRIMARY);
        styleStatCard(cardDangLam, lblT2, UITheme.SUCCESS);
        styleStatCard(cardNgayCong, lblT3, new Color(14, 116, 144));
        styleStatCard(cardBienBan, lblT4, UITheme.WARNING);
        styleStatCard(cardBoiThuong, lblT5, UITheme.DANGER);

        pnlNvTab.setBorder(new EmptyBorder(12, 12, 12, 12));
        pnlBbTab.setBorder(new EmptyBorder(12, 12, 12, 12));

        for (JButton b : new JButton[]{btnAdd, btnEdit, btnDel, btnCsv, btnReload, btnAddBB, btnDelBB}) {
            UITheme.styleActionButton(b);
        }

        tblNV.setModel(nvModel);
        UITheme.styleTable(tblNV);
        UITheme.attachSearchFilter(tblNV, nvModel, txtNvSearch);

        tblBB.setModel(bbModel);
        UITheme.styleTable(tblBB);
        UITheme.attachSearchFilter(tblBB, bbModel, txtBbSearch);

        refreshAll();
    }

    private void styleStatCard(JPanel card, JLabel titleLbl, Color accent) {
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
            new EmptyBorder(10, 12, 10, 12)
        ));
        titleLbl.setForeground(UITheme.MUTED_TEXT);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlNorth = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        pnlStats = new javax.swing.JPanel();
        cardTongNV = new javax.swing.JPanel();
        lblT1 = new javax.swing.JLabel();
        lblStatTongNV = new javax.swing.JLabel();
        cardDangLam = new javax.swing.JPanel();
        lblT2 = new javax.swing.JLabel();
        lblStatDangLam = new javax.swing.JLabel();
        cardNgayCong = new javax.swing.JPanel();
        lblT3 = new javax.swing.JLabel();
        lblStatNgayCong = new javax.swing.JLabel();
        cardBienBan = new javax.swing.JPanel();
        lblT4 = new javax.swing.JLabel();
        lblStatBienBan = new javax.swing.JLabel();
        cardBoiThuong = new javax.swing.JPanel();
        lblT5 = new javax.swing.JLabel();
        lblStatBoiThuong = new javax.swing.JLabel();
        tabbedPane = new javax.swing.JTabbedPane();
        pnlNvTab = new javax.swing.JPanel();
        pnlNvTop = new javax.swing.JPanel();
        pnlNvSearch = new javax.swing.JPanel();
        lblNvSearch = new javax.swing.JLabel();
        txtNvSearch = new javax.swing.JTextField();
        pnlNvBtns = new javax.swing.JPanel();
        btnAdd = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnDel = new javax.swing.JButton();
        btnCsv = new javax.swing.JButton();
        btnReload = new javax.swing.JButton();
        scrollNV = new javax.swing.JScrollPane();
        tblNV = new javax.swing.JTable();
        pnlBbTab = new javax.swing.JPanel();
        pnlBbTop = new javax.swing.JPanel();
        pnlBbSearch = new javax.swing.JPanel();
        lblBbSearch = new javax.swing.JLabel();
        txtBbSearch = new javax.swing.JTextField();
        pnlBbBtns = new javax.swing.JPanel();
        btnAddBB = new javax.swing.JButton();
        btnDelBB = new javax.swing.JButton();
        scrollBB = new javax.swing.JScrollPane();
        tblBB = new javax.swing.JTable();

        setBackground(new java.awt.Color(248, 250, 252));
        setLayout(new java.awt.BorderLayout(12, 12));

        pnlNorth.setOpaque(false);
        pnlNorth.setLayout(new java.awt.BorderLayout(0, 10));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Quản lý Nhân viên, Biên bản sự vụ & Thống kê");
        pnlNorth.add(lblTitle, java.awt.BorderLayout.NORTH);

        pnlStats.setOpaque(false);
        pnlStats.setLayout(new java.awt.GridLayout(1, 5, 10, 0));

        cardTongNV.setBackground(new java.awt.Color(255, 255, 255));
        cardTongNV.setLayout(new java.awt.BorderLayout(0, 4));

        lblT1.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblT1.setText("Tổng nhân viên");
        cardTongNV.add(lblT1, java.awt.BorderLayout.NORTH);

        lblStatTongNV.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblStatTongNV.setText("0");
        cardTongNV.add(lblStatTongNV, java.awt.BorderLayout.CENTER);

        pnlStats.add(cardTongNV);

        cardDangLam.setBackground(new java.awt.Color(255, 255, 255));
        cardDangLam.setLayout(new java.awt.BorderLayout(0, 4));

        lblT2.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblT2.setText("Đang làm việc");
        cardDangLam.add(lblT2, java.awt.BorderLayout.NORTH);

        lblStatDangLam.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblStatDangLam.setText("0");
        cardDangLam.add(lblStatDangLam, java.awt.BorderLayout.CENTER);

        pnlStats.add(cardDangLam);

        cardNgayCong.setBackground(new java.awt.Color(255, 255, 255));
        cardNgayCong.setLayout(new java.awt.BorderLayout(0, 4));

        lblT3.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblT3.setText("Tổng ngày công");
        cardNgayCong.add(lblT3, java.awt.BorderLayout.NORTH);

        lblStatNgayCong.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblStatNgayCong.setText("0");
        cardNgayCong.add(lblStatNgayCong, java.awt.BorderLayout.CENTER);

        pnlStats.add(cardNgayCong);

        cardBienBan.setBackground(new java.awt.Color(255, 255, 255));
        cardBienBan.setLayout(new java.awt.BorderLayout(0, 4));

        lblT4.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblT4.setText("Số biên bản");
        cardBienBan.add(lblT4, java.awt.BorderLayout.NORTH);

        lblStatBienBan.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblStatBienBan.setText("0");
        cardBienBan.add(lblStatBienBan, java.awt.BorderLayout.CENTER);

        pnlStats.add(cardBienBan);

        cardBoiThuong.setBackground(new java.awt.Color(255, 255, 255));
        cardBoiThuong.setLayout(new java.awt.BorderLayout(0, 4));

        lblT5.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblT5.setText("Tổng bồi thường");
        cardBoiThuong.add(lblT5, java.awt.BorderLayout.NORTH);

        lblStatBoiThuong.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblStatBoiThuong.setText("0 đ");
        cardBoiThuong.add(lblStatBoiThuong, java.awt.BorderLayout.CENTER);

        pnlStats.add(cardBoiThuong);

        pnlNorth.add(pnlStats, java.awt.BorderLayout.CENTER);

        add(pnlNorth, java.awt.BorderLayout.NORTH);

        tabbedPane.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N

        pnlNvTab.setBackground(new java.awt.Color(255, 255, 255));
        pnlNvTab.setLayout(new java.awt.BorderLayout(10, 10));

        pnlNvTop.setOpaque(false);
        pnlNvTop.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        pnlNvSearch.setOpaque(false);
        pnlNvSearch.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblNvSearch.setText("Tìm kiếm:");
        pnlNvSearch.add(lblNvSearch);

        txtNvSearch.setColumns(26);
        pnlNvSearch.add(txtNvSearch);

        pnlNvTop.add(pnlNvSearch);

        pnlNvBtns.setOpaque(false);
        pnlNvBtns.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 4));

        btnAdd.setBackground(new java.awt.Color(37, 99, 235));
        btnAdd.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setText("+ Thêm NV");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        pnlNvBtns.add(btnAdd);

        btnEdit.setBackground(new java.awt.Color(22, 163, 74));
        btnEdit.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnEdit.setForeground(new java.awt.Color(255, 255, 255));
        btnEdit.setText("Sửa NV");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });
        pnlNvBtns.add(btnEdit);

        btnDel.setBackground(new java.awt.Color(220, 38, 38));
        btnDel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnDel.setForeground(new java.awt.Color(255, 255, 255));
        btnDel.setText("Xóa NV");
        btnDel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDelActionPerformed(evt);
            }
        });
        pnlNvBtns.add(btnDel);

        btnCsv.setBackground(new java.awt.Color(14, 116, 144));
        btnCsv.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnCsv.setForeground(new java.awt.Color(255, 255, 255));
        btnCsv.setText("Xuất CSV");
        btnCsv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCsvActionPerformed(evt);
            }
        });
        pnlNvBtns.add(btnCsv);

        btnReload.setBackground(new java.awt.Color(100, 116, 139));
        btnReload.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnReload.setForeground(new java.awt.Color(255, 255, 255));
        btnReload.setText("Tải lại");
        btnReload.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReloadActionPerformed(evt);
            }
        });
        pnlNvBtns.add(btnReload);

        pnlNvTop.add(pnlNvBtns);

        pnlNvTab.add(pnlNvTop, java.awt.BorderLayout.NORTH);

        tblNV.setRowHeight(30);
        scrollNV.setViewportView(tblNV);

        pnlNvTab.add(scrollNV, java.awt.BorderLayout.CENTER);

        tabbedPane.addTab("Hồ sơ Nhân viên", pnlNvTab);

        pnlBbTab.setBackground(new java.awt.Color(255, 255, 255));
        pnlBbTab.setLayout(new java.awt.BorderLayout(10, 10));

        pnlBbTop.setOpaque(false);
        pnlBbTop.setLayout(new java.awt.BorderLayout());

        pnlBbSearch.setOpaque(false);
        pnlBbSearch.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblBbSearch.setText("Tìm biên bản:");
        pnlBbSearch.add(lblBbSearch);

        txtBbSearch.setColumns(22);
        pnlBbSearch.add(txtBbSearch);

        pnlBbTop.add(pnlBbSearch, java.awt.BorderLayout.WEST);

        pnlBbBtns.setOpaque(false);
        pnlBbBtns.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 5));

        btnAddBB.setBackground(new java.awt.Color(37, 99, 235));
        btnAddBB.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnAddBB.setForeground(new java.awt.Color(255, 255, 255));
        btnAddBB.setText("+ Lập biên bản");
        btnAddBB.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddBBActionPerformed(evt);
            }
        });
        pnlBbBtns.add(btnAddBB);

        btnDelBB.setBackground(new java.awt.Color(220, 38, 38));
        btnDelBB.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnDelBB.setForeground(new java.awt.Color(255, 255, 255));
        btnDelBB.setText("Xóa biên bản");
        btnDelBB.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDelBBActionPerformed(evt);
            }
        });
        pnlBbBtns.add(btnDelBB);

        pnlBbTop.add(pnlBbBtns, java.awt.BorderLayout.EAST);

        pnlBbTab.add(pnlBbTop, java.awt.BorderLayout.NORTH);

        tblBB.setRowHeight(30);
        scrollBB.setViewportView(tblBB);

        pnlBbTab.add(scrollBB, java.awt.BorderLayout.CENTER);

        tabbedPane.addTab("Biên bản sự vụ", pnlBbTab);

        add(tabbedPane, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        openNhanVienDialog(null);
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        NhanVien nv = getSelectedNhanVien();
        if (nv != null) openNhanVienDialog(nv);
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDelActionPerformed
        deleteSelectedNhanVien();
    }//GEN-LAST:event_btnDelActionPerformed

    private void btnCsvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCsvActionPerformed
        exportStatsCsv();
    }//GEN-LAST:event_btnCsvActionPerformed

    private void btnReloadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReloadActionPerformed
        refreshAll();
    }//GEN-LAST:event_btnReloadActionPerformed

    private void btnAddBBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddBBActionPerformed
        openBienBanDialog();
    }//GEN-LAST:event_btnAddBBActionPerformed

    private void btnDelBBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDelBBActionPerformed
        deleteSelectedBienBan();
    }//GEN-LAST:event_btnDelBBActionPerformed

    public void refreshAll() {
        nvModel.setRowCount(0);
        for (NhanVien nv : nhanVienDAO.getAll()) {
            nvModel.addRow(new Object[]{nv.getMaNV(), nv.getHoTen(), nv.getCccd(), nv.getChucVu(), nv.getSdt(), nv.getNgayCong(), nv.getTrangThai()});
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
            bw.write("MaNV,HoTen,CCCD,ChucVu,SDT,NgayCong,TrangThai,SoBienBan,TongBoiThuong\n");
            for (NhanVien nv : nvList) {
                long soBB = bbList.stream().filter(b -> b.getMaNV().equalsIgnoreCase(nv.getMaNV())).count();
                long tongBT = bbList.stream().filter(b -> b.getMaNV().equalsIgnoreCase(nv.getMaNV())).mapToLong(BienBan::getChiPhiBoiThuong).sum();
                bw.write(String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%d,\"%s\",%d,%d\n",
                    nv.getMaNV(), nv.getHoTen(), nv.getCccd(), nv.getChucVu(), nv.getSdt(),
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
            (String) nvModel.getValueAt(r, 4),
            (Integer) nvModel.getValueAt(r, 5),
            (String) nvModel.getValueAt(r, 6)
        );
    }

    private void openNhanVienDialog(NhanVien editing) {
        boolean isNew = (editing == null);
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, isNew ? "Thêm nhân viên mới" : "Cập nhật thông tin nhân viên", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JTextField txtMa = new JTextField(isNew ? UITheme.nextCode("NV", nvModel, 0) : editing.getMaNV(), 20);
        txtMa.setEditable(isNew);
        JTextField txtTen = new JTextField(isNew ? "" : editing.getHoTen(), 20);
        JTextField txtCccd = new JTextField(isNew ? "" : editing.getCccd(), 20);
        JComboBox<String> cboChucVu = new JComboBox<>(CHUC_VU);
        if (!isNew) cboChucVu.setSelectedItem(editing.getChucVu());
        JTextField txtSdt = new JTextField(isNew ? "" : editing.getSdt(), 20);
        JSpinner spnCong = new JSpinner(new SpinnerNumberModel(isNew ? 0 : editing.getNgayCong(), 0, 31, 1));
        JComboBox<String> cboTrangThai = new JComboBox<>(new String[]{"Đang làm việc", "Tạm nghỉ", "Đã nghỉ việc"});
        if (!isNew) cboTrangThai.setSelectedItem(editing.getTrangThai());

        JCheckBox chkCreateAcc = new JCheckBox("Tạo kèm tài khoản đăng nhập cho nhân viên này");
        chkCreateAcc.setBackground(Color.WHITE);
        List<String> existingTkIds = taiKhoanDAO.getAll().stream().map(TaiKhoan::getMaTK).toList();
        JTextField txtMaTK = new JTextField(UITheme.nextCode("TK", existingTkIds), 18);
        JTextField txtUser = new JTextField(18);
        JPasswordField txtPass = new JPasswordField(18);
        JComboBox<String> cboRole = new JComboBox<>(ROLES);

        JPanel accPanel = new JPanel(new GridBagLayout());
        accPanel.setBackground(UITheme.CONTENT_BG);
        accPanel.setBorder(BorderFactory.createTitledBorder("Thông tin tài khoản đi kèm"));
        GridBagConstraints ag = new GridBagConstraints();
        ag.insets = new Insets(4, 6, 4, 6);
        ag.anchor = GridBagConstraints.WEST;
        UITheme.addFormRow(accPanel, ag, 0, "Mã TK:", txtMaTK);
        UITheme.addFormRow(accPanel, ag, 1, "Tên đăng nhập:", txtUser);
        UITheme.addFormRow(accPanel, ag, 2, "Mật khẩu:", txtPass);
        UITheme.addFormRow(accPanel, ag, 3, "Vai trò:", cboRole);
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

        UITheme.addFormRow(form, g, 0, "Mã nhân viên:", txtMa);
        UITheme.addFormRow(form, g, 1, "Họ tên:", txtTen);
        UITheme.addFormRow(form, g, 2, "Số CCCD (12 số):", txtCccd);
        UITheme.addFormRow(form, g, 3, "Chức vụ:", cboChucVu);
        UITheme.addFormRow(form, g, 4, "Số điện thoại:", txtSdt);
        UITheme.addFormRow(form, g, 5, "Ngày công:", spnCong);
        UITheme.addFormRow(form, g, 6, "Trạng thái:", cboTrangThai);

        if (isNew) {
            g.gridx = 0; g.gridy = 7; g.gridwidth = 2; g.fill = GridBagConstraints.HORIZONTAL;
            form.add(chkCreateAcc, g);
            g.gridy = 8;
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
                    txtCccd.getText().trim(),
                    (String) cboChucVu.getSelectedItem(),
                    txtSdt.getText().trim(),
                    (Integer) spnCong.getValue(),
                    (String) cboTrangThai.getSelectedItem()
                );
                if (isNew) {
                    if (chkCreateAcc.isSelected()) {
                        TaiKhoan tk = new TaiKhoan(
                            txtMaTK.getText().trim(), nv.getMaNV(), nv.getHoTen(),
                            txtUser.getText().trim(), "", (String) cboRole.getSelectedItem(), "Hoạt động"
                        );
                        nhanVienDAO.insertWithAccount(nv, tk, new String(txtPass.getPassword()));
                    } else {
                        nhanVienDAO.insert(nv);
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

        JTextField txtMa = new JTextField(UITheme.nextCode("BB", bbModel, 0), 20);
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

        UITheme.addFormRow(form, g, 0, "Mã biên bản:", txtMa);
        UITheme.addFormRow(form, g, 1, "Nhân viên liên quan:", cboNV);
        UITheme.addFormRow(form, g, 2, "Nội dung sự vụ:", new JScrollPane(txtNoiDung));
        UITheme.addFormRow(form, g, 3, "Chi phí bồi thường (VNĐ):", spnChiPhi);
        UITheme.addFormRow(form, g, 4, "Ngày lập (YYYY-MM-DD):", txtNgay);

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
        try {
            bienBanDAO.delete(maBB);
            refreshAll();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể xóa biên bản", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnAddBB;
    private javax.swing.JButton btnCsv;
    private javax.swing.JButton btnDel;
    private javax.swing.JButton btnDelBB;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnReload;
    private javax.swing.JPanel cardBienBan;
    private javax.swing.JPanel cardBoiThuong;
    private javax.swing.JPanel cardDangLam;
    private javax.swing.JPanel cardNgayCong;
    private javax.swing.JPanel cardTongNV;
    private javax.swing.JLabel lblBbSearch;
    private javax.swing.JLabel lblNvSearch;
    private javax.swing.JLabel lblStatBienBan;
    private javax.swing.JLabel lblStatBoiThuong;
    private javax.swing.JLabel lblStatDangLam;
    private javax.swing.JLabel lblStatNgayCong;
    private javax.swing.JLabel lblStatTongNV;
    private javax.swing.JLabel lblT1;
    private javax.swing.JLabel lblT2;
    private javax.swing.JLabel lblT3;
    private javax.swing.JLabel lblT4;
    private javax.swing.JLabel lblT5;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBbBtns;
    private javax.swing.JPanel pnlBbSearch;
    private javax.swing.JPanel pnlBbTab;
    private javax.swing.JPanel pnlBbTop;
    private javax.swing.JPanel pnlNorth;
    private javax.swing.JPanel pnlNvBtns;
    private javax.swing.JPanel pnlNvSearch;
    private javax.swing.JPanel pnlNvTab;
    private javax.swing.JPanel pnlNvTop;
    private javax.swing.JPanel pnlStats;
    private javax.swing.JScrollPane scrollBB;
    private javax.swing.JScrollPane scrollNV;
    private javax.swing.JTabbedPane tabbedPane;
    private javax.swing.JTable tblBB;
    private javax.swing.JTable tblNV;
    private javax.swing.JTextField txtBbSearch;
    private javax.swing.JTextField txtNvSearch;
    // End of variables declaration//GEN-END:variables
}
