package ui.panel;

import dao.DonHangDAO;
import dao.GoiChupDAO;
import dao.KhachHangDAO;
import dao.PhongConceptDAO;
import model.DonHang;
import model.GoiChup;
import model.KhachHang;
import model.PhongConcept;
import ui.UITheme;
import util.FormatUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Phân hệ 4: Quản lý Đơn hàng (JOIN đầy đủ Khách hàng, Gói chụp, Phòng Concept;
 * Xem chi tiết, Tạo/Sửa có chặn 'Đã hoàn tất', Hủy đơn đúng trạng thái).
 */
public class DonHangPanel extends JPanel {

    private static final DateTimeFormatter INPUT_DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String[] TRANG_THAI = {"Chờ chụp", "Đã đặt cọc", "Đang chụp", "Đã hoàn tất", "Đã hủy"};

    private final DonHangDAO donHangDAO = new DonHangDAO();
    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final GoiChupDAO goiChupDAO = new GoiChupDAO();
    private final PhongConceptDAO phongDAO = new PhongConceptDAO();

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Mã ĐH", "Khách hàng", "Gói chụp", "Phòng Concept", "Ngày chụp", "Tổng tiền", "Tiền cọc", "Trạng thái"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public DonHangPanel() {
        initComponents();
        postInit();
    }

    private void postInit() {
        setBorder(new EmptyBorder(18, 20, 18, 20));
        pnlCard.setBorder(new EmptyBorder(14, 14, 14, 14));
        for (JButton b : new JButton[]{btnAdd, btnDetail, btnEdit, btnCancel, btnReload}) {
            b.setFocusPainted(false); b.setOpaque(true); b.setBorderPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setBorder(new EmptyBorder(8, 14, 8, 14));
        }
        tblData.setModel(model);
        UITheme.styleTable(tblData);
        UITheme.attachSearchFilter(tblData, model, txtSearch);
        loadData();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        pnlCard = new javax.swing.JPanel();
        pnlTop = new javax.swing.JPanel();
        pnlSearch = new javax.swing.JPanel();
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        pnlButtons = new javax.swing.JPanel();
        btnAdd = new javax.swing.JButton();
        btnDetail = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();
        btnReload = new javax.swing.JButton();
        scrollPane = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();

        setBackground(new java.awt.Color(248, 250, 252));
        setLayout(new java.awt.BorderLayout(12, 12));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblTitle.setText("Quản lý Đơn hàng dịch vụ");
        add(lblTitle, java.awt.BorderLayout.NORTH);

        pnlCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlCard.setLayout(new java.awt.BorderLayout(10, 10));

        pnlTop.setOpaque(false);
        pnlTop.setLayout(new java.awt.BorderLayout());

        pnlSearch.setOpaque(false);
        pnlSearch.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblSearch.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblSearch.setText("Tìm đơn hàng:");
        pnlSearch.add(lblSearch);

        txtSearch.setColumns(22);
        pnlSearch.add(txtSearch);

        pnlTop.add(pnlSearch, java.awt.BorderLayout.WEST);

        pnlButtons.setOpaque(false);
        pnlButtons.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 5));

        btnAdd.setBackground(new java.awt.Color(37, 99, 235));
        btnAdd.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setText("+ Tạo đơn");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        pnlButtons.add(btnAdd);

        btnDetail.setBackground(new java.awt.Color(14, 116, 144));
        btnDetail.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnDetail.setForeground(new java.awt.Color(255, 255, 255));
        btnDetail.setText("Xem chi tiết");
        btnDetail.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDetailActionPerformed(evt);
            }
        });
        pnlButtons.add(btnDetail);

        btnEdit.setBackground(new java.awt.Color(22, 163, 74));
        btnEdit.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnEdit.setForeground(new java.awt.Color(255, 255, 255));
        btnEdit.setText("Sửa đơn");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });
        pnlButtons.add(btnEdit);

        btnCancel.setBackground(new java.awt.Color(220, 38, 38));
        btnCancel.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnCancel.setForeground(new java.awt.Color(255, 255, 255));
        btnCancel.setText("Hủy đơn");
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });
        pnlButtons.add(btnCancel);

        btnReload.setBackground(new java.awt.Color(100, 116, 139));
        btnReload.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnReload.setForeground(new java.awt.Color(255, 255, 255));
        btnReload.setText("Tải lại");
        btnReload.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReloadActionPerformed(evt);
            }
        });
        pnlButtons.add(btnReload);

        pnlTop.add(pnlButtons, java.awt.BorderLayout.EAST);

        pnlCard.add(pnlTop, java.awt.BorderLayout.NORTH);

        tblData.setRowHeight(30);
        scrollPane.setViewportView(tblData);

        pnlCard.add(scrollPane, java.awt.BorderLayout.CENTER);

        add(pnlCard, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        openDonHangDialog(null);
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnDetailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDetailActionPerformed
        openDetailDialog();
    }//GEN-LAST:event_btnDetailActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        DonHang dh = getSelectedDonHang();
        if (dh == null) return;
        if ("Đã hoàn tất".equalsIgnoreCase(dh.getTrangThai())) {
            JOptionPane.showMessageDialog(this,
                "Không thể sửa đơn hàng '" + dh.getMaDH() + "' vì đơn đã ở trạng thái 'Đã hoàn tất'.",
                "Không được phép sửa", JOptionPane.WARNING_MESSAGE);
            return;
        }
        openDonHangDialog(dh);
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        cancelSelectedDonHang();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnReloadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReloadActionPerformed
        loadData();
    }//GEN-LAST:event_btnReloadActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnDetail;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnReload;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlCard;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JTable tblData;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables

    public void loadData() {
        model.setRowCount(0);
        for (DonHang dh : donHangDAO.getAll()) {
            model.addRow(new Object[]{
                dh.getMaDH(),
                dh.getTenKhachHang(),
                dh.getTenGoi(),
                dh.getTenPhong(),
                FormatUtil.formatDateTime(dh.getNgayChup()),
                FormatUtil.formatVnd(dh.getTongTien()),
                FormatUtil.formatVnd(dh.getTienCoc()),
                dh.getTrangThai()
            });
        }
    }

    private DonHang getSelectedDonHang() {
        int vr = tblData.getSelectedRow();
        if (vr < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một đơn hàng trong bảng.", "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String maDH = (String) model.getValueAt(tblData.convertRowIndexToModel(vr), 0);
        return donHangDAO.getById(maDH);
    }

    private void openDetailDialog() {
        DonHang dh = getSelectedDonHang();
        if (dh == null) return;

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Chi tiết Đơn hàng — " + dh.getMaDH(), Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(18, 22, 12, 22));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 12);
        g.anchor = GridBagConstraints.WEST;

        long conLai = Math.max(0, dh.getTongTien() - dh.getTienCoc());
        addDetailRow(form, g, 0, "Mã đơn hàng:", dh.getMaDH());
        addDetailRow(form, g, 1, "Khách hàng:", dh.getMaKH() + " - " + dh.getTenKhachHang());
        addDetailRow(form, g, 2, "Gói chụp dịch vụ:", dh.getMaGoi() + " - " + dh.getTenGoi());
        addDetailRow(form, g, 3, "Phòng chụp Concept:", dh.getMaPhong() + " - " + dh.getTenPhong());
        addDetailRow(form, g, 4, "Thời gian chụp:", FormatUtil.formatDateTime(dh.getNgayChup()));
        addDetailRow(form, g, 5, "Tổng giá trị đơn:", FormatUtil.formatVnd(dh.getTongTien()));
        addDetailRow(form, g, 6, "Tiền đã đặt cọc:", FormatUtil.formatVnd(dh.getTienCoc()));
        addDetailRow(form, g, 7, "Còn phải thanh toán:", FormatUtil.formatVnd(conLai));
        addDetailRow(form, g, 8, "Trạng thái hiện tại:", dh.getTrangThai());

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btns.setBackground(UITheme.CONTENT_BG);
        JButton btnClose = UITheme.createButton("Đóng", UITheme.PRIMARY);
        btnClose.addActionListener(e -> dlg.dispose());
        btns.add(btnClose);

        dlg.setLayout(new BorderLayout());
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btns, BorderLayout.SOUTH);
        dlg.pack();
        dlg.setLocationRelativeTo(owner);
        dlg.setVisible(true);
    }

    private void openDonHangDialog(DonHang editing) {
        boolean isNew = (editing == null);
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, isNew ? "Tạo đơn hàng mới" : "Sửa đơn hàng — " + editing.getMaDH(), Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JTextField txtMa = new JTextField(isNew ? "DH0" + (model.getRowCount() + 1) : editing.getMaDH(), 22);
        txtMa.setEditable(isNew);

        List<KhachHang> khList = khachHangDAO.getAll();
        JComboBox<KhachHang> cboKH = new JComboBox<>(khList.toArray(new KhachHang[0]));
        List<GoiChup> gcList = goiChupDAO.getAll();
        JComboBox<GoiChup> cboGoi = new JComboBox<>(gcList.toArray(new GoiChup[0]));
        List<PhongConcept> pcList = phongDAO.getAll();
        JComboBox<PhongConcept> cboPhong = new JComboBox<>(pcList.toArray(new PhongConcept[0]));

        JTextField txtNgay = new JTextField(
            isNew ? LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).format(INPUT_DT_FMT)
                  : editing.getNgayChup().format(INPUT_DT_FMT), 22
        );
        long initTotal = isNew && !gcList.isEmpty() ? gcList.get(0).getGiaGoi() : (isNew ? 1_000_000L : editing.getTongTien());
        JSpinner spnTong = new JSpinner(new SpinnerNumberModel(initTotal, 0L, 500_000_000L, 100_000L));
        JSpinner spnCoc = new JSpinner(new SpinnerNumberModel(isNew ? 0L : editing.getTienCoc(), 0L, 500_000_000L, 100_000L));
        JComboBox<String> cboTrangThai = new JComboBox<>(TRANG_THAI);

        if (!isNew) {
            for (KhachHang k : khList) if (k.getMaKH().equalsIgnoreCase(editing.getMaKH())) cboKH.setSelectedItem(k);
            for (GoiChup g : gcList) if (g.getMaGoi().equalsIgnoreCase(editing.getMaGoi())) cboGoi.setSelectedItem(g);
            for (PhongConcept p : pcList) if (p.getMaPhong().equalsIgnoreCase(editing.getMaPhong())) cboPhong.setSelectedItem(p);
            cboTrangThai.setSelectedItem(editing.getTrangThai());
        } else {
            cboGoi.addActionListener(e -> {
                GoiChup sel = (GoiChup) cboGoi.getSelectedItem();
                if (sel != null) spnTong.setValue(sel.getGiaGoi());
            });
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        addFormRow(form, g, 0, "Mã đơn hàng:", txtMa);
        addFormRow(form, g, 1, "Khách hàng:", cboKH);
        addFormRow(form, g, 2, "Gói chụp:", cboGoi);
        addFormRow(form, g, 3, "Phòng Concept:", cboPhong);
        addFormRow(form, g, 4, "Ngày chụp (yyyy-MM-dd HH:mm):", txtNgay);
        addFormRow(form, g, 5, "Tổng tiền (VNĐ):", spnTong);
        addFormRow(form, g, 6, "Tiền đặt cọc (VNĐ):", spnCoc);
        addFormRow(form, g, 7, "Trạng thái:", cboTrangThai);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btns.setBackground(UITheme.CONTENT_BG);
        JButton btnCancel = UITheme.createButton("Hủy", UITheme.MUTED_TEXT);
        JButton btnSave = UITheme.createButton(isNew ? "Tạo đơn hàng" : "Lưu thay đổi", UITheme.PRIMARY);
        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            try {
                KhachHang kh = (KhachHang) cboKH.getSelectedItem();
                GoiChup gc = (GoiChup) cboGoi.getSelectedItem();
                PhongConcept pc = (PhongConcept) cboPhong.getSelectedItem();
                LocalDateTime ngayChup = LocalDateTime.parse(txtNgay.getText().trim(), INPUT_DT_FMT);
                DonHang dh = new DonHang(
                    txtMa.getText().trim(),
                    kh.getMaKH(), pc.getMaPhong(), gc.getMaGoi(),
                    ngayChup,
                    ((Number) spnTong.getValue()).longValue(),
                    ((Number) spnCoc.getValue()).longValue(),
                    (String) cboTrangThai.getSelectedItem()
                );
                if (isNew) donHangDAO.insert(dh);
                else donHangDAO.update(dh);
                loadData();
                JOptionPane.showMessageDialog(dlg, isNew ? "Tạo đơn hàng thành công!" : "Cập nhật đơn hàng thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Lỗi: " + ex.getMessage(), "Không thể lưu đơn hàng", JOptionPane.ERROR_MESSAGE);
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

    private void cancelSelectedDonHang() {
        DonHang dh = getSelectedDonHang();
        if (dh == null) return;
        if ("Đã hoàn tất".equalsIgnoreCase(dh.getTrangThai()) || "Đang chụp".equalsIgnoreCase(dh.getTrangThai())) {
            JOptionPane.showMessageDialog(this,
                "Không được phép hủy đơn hàng '" + dh.getMaDH() + "' đang ở trạng thái '" + dh.getTrangThai() + "'.",
                "Không được phép hủy", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Hủy đơn hàng — " + dh.getMaDH(), Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JTextArea txtLyDo = new JTextArea(3, 24);
        txtLyDo.setLineWrap(true);
        txtLyDo.setWrapStyleWord(true);
        txtLyDo.setFont(UITheme.FONT_REGULAR);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        addFormRow(form, g, 0, "Đơn hàng:", new JLabel(dh.getMaDH() + " — " + dh.getTenKhachHang()));
        addFormRow(form, g, 1, "Lý do hủy (*):", new JScrollPane(txtLyDo));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btns.setBackground(UITheme.CONTENT_BG);
        JButton btnBack = UITheme.createButton("Đóng", UITheme.MUTED_TEXT);
        JButton btnConfirm = UITheme.createButton("Xác nhận hủy đơn", UITheme.DANGER);
        btnBack.addActionListener(e -> dlg.dispose());
        btnConfirm.addActionListener(e -> {
            try {
                String msg = donHangDAO.huyDonHang(dh.getMaDH(), txtLyDo.getText().trim());
                loadData();
                JOptionPane.showMessageDialog(dlg, msg, "Thành công", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Không thể hủy đơn", JOptionPane.ERROR_MESSAGE);
            }
        });
        btns.add(btnBack);
        btns.add(btnConfirm);

        dlg.setLayout(new BorderLayout());
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btns, BorderLayout.SOUTH);
        dlg.pack();
        dlg.setLocationRelativeTo(owner);
        dlg.setVisible(true);
    }

    private void addFormRow(JPanel panel, GridBagConstraints g, int row, String label, JComponent comp) {
        g.gridx = 0; g.gridy = row; g.fill = GridBagConstraints.NONE; g.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_BOLD);
        panel.add(lbl, g);

        g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        comp.setFont(UITheme.FONT_REGULAR);
        panel.add(comp, g);
    }

    private void addDetailRow(JPanel panel, GridBagConstraints g, int row, String label, String value) {
        g.gridx = 0; g.gridy = row; g.fill = GridBagConstraints.NONE; g.weightx = 0;
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_BOLD);
        l.setForeground(UITheme.MUTED_TEXT);
        panel.add(l, g);

        g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        JLabel v = new JLabel(value);
        v.setFont(UITheme.FONT_REGULAR);
        panel.add(v, g);
    }
}
