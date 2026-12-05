package ui.panel;

import dao.GoiChupDAO;
import model.GoiChup;
import ui.UITheme;
import util.FormatUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Phân hệ 6: Quản lý Dịch vụ (Gói chụp).
 * CRUD gói chụp, xem chi tiết, kiểm tra trùng tên & tự động chuyển 'Ngừng sử dụng'
 * nếu gói đã từng được sử dụng trong đơn hàng.
 */
public class GoiChupPanel extends JPanel {

    private final GoiChupDAO goiChupDAO = new GoiChupDAO();

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Mã gói", "Tên gói chụp", "Giá gói (VNĐ)", "Số ảnh chỉnh sửa", "Trạng thái"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public GoiChupPanel() {
        initComponents();
        postInit();
    }

    private void postInit() {
        setBorder(new EmptyBorder(18, 20, 18, 20));
        pnlCard.setBorder(new EmptyBorder(14, 14, 14, 14));
        for (JButton b : new JButton[]{btnAdd, btnDetail, btnEdit, btnDel, btnReload}) {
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
        btnDel = new javax.swing.JButton();
        btnReload = new javax.swing.JButton();
        scrollPane = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();

        setBackground(new java.awt.Color(248, 250, 252));
        setLayout(new java.awt.BorderLayout(12, 12));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblTitle.setText("Quản lý Dịch vụ (Gói chụp)");
        add(lblTitle, java.awt.BorderLayout.NORTH);

        pnlCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlCard.setLayout(new java.awt.BorderLayout(10, 10));

        pnlTop.setOpaque(false);
        pnlTop.setLayout(new java.awt.BorderLayout());

        pnlSearch.setOpaque(false);
        pnlSearch.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblSearch.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblSearch.setText("Tìm gói chụp:");
        pnlSearch.add(lblSearch);

        txtSearch.setColumns(22);
        pnlSearch.add(txtSearch);

        pnlTop.add(pnlSearch, java.awt.BorderLayout.WEST);

        pnlButtons.setOpaque(false);
        pnlButtons.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 5));

        btnAdd.setBackground(new java.awt.Color(37, 99, 235));
        btnAdd.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setText("+ Thêm gói");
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
        btnEdit.setText("Sửa gói");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });
        pnlButtons.add(btnEdit);

        btnDel.setBackground(new java.awt.Color(220, 38, 38));
        btnDel.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnDel.setForeground(new java.awt.Color(255, 255, 255));
        btnDel.setText("Xóa / Ngừng sử dụng");
        btnDel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDelActionPerformed(evt);
            }
        });
        pnlButtons.add(btnDel);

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
        openGoiChupDialog(null);
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnDetailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDetailActionPerformed
        openDetailDialog();
    }//GEN-LAST:event_btnDetailActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        GoiChup g = getSelectedGoiChup();
        if (g != null) openGoiChupDialog(g);
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDelActionPerformed
        deleteOrDisableSelectedGoi();
    }//GEN-LAST:event_btnDelActionPerformed

    private void btnReloadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReloadActionPerformed
        loadData();
    }//GEN-LAST:event_btnReloadActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDel;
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
        for (GoiChup g : goiChupDAO.getAll()) {
            model.addRow(new Object[]{
                g.getMaGoi(), g.getTenGoi(), FormatUtil.formatVnd(g.getGiaGoi()),
                g.getSoAnhChinhSua(), g.getTrangThai()
            });
        }
    }

    private GoiChup getSelectedGoiChup() {
        int vr = tblData.getSelectedRow();
        if (vr < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một gói chụp trong bảng.", "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String maGoi = (String) model.getValueAt(tblData.convertRowIndexToModel(vr), 0);
        return goiChupDAO.getAll().stream()
            .filter(g -> g.getMaGoi().equalsIgnoreCase(maGoi))
            .findFirst().orElse(null);
    }

    private void openDetailDialog() {
        GoiChup goi = getSelectedGoiChup();
        if (goi == null) return;
        boolean used = goiChupDAO.isUsedInOrders(goi.getMaGoi());

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Chi tiết Gói chụp — " + goi.getMaGoi(), Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(18, 22, 12, 22));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 12);
        g.anchor = GridBagConstraints.WEST;

        addDetailRow(form, g, 0, "Mã gói chụp:", goi.getMaGoi());
        addDetailRow(form, g, 1, "Tên gói dịch vụ:", goi.getTenGoi());
        addDetailRow(form, g, 2, "Giá niêm yết:", FormatUtil.formatVnd(goi.getGiaGoi()));
        addDetailRow(form, g, 3, "Số ảnh chỉnh sửa:", goi.getSoAnhChinhSua() + " ảnh");
        addDetailRow(form, g, 4, "Trạng thái kinh doanh:", goi.getTrangThai());
        addDetailRow(form, g, 5, "Tình trạng đơn hàng:", used ? "Đã phát sinh đơn hàng (chỉ chuyển Ngừng sử dụng khi xóa)" : "Chưa có đơn hàng (có thể xóa trực tiếp)");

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

    private void openGoiChupDialog(GoiChup editing) {
        boolean isNew = (editing == null);
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, isNew ? "Thêm gói chụp mới" : "Cập nhật gói chụp — " + editing.getMaGoi(), Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JTextField txtMa = new JTextField(isNew ? "G0" + (model.getRowCount() + 1) : editing.getMaGoi(), 22);
        txtMa.setEditable(isNew);
        JTextField txtTen = new JTextField(isNew ? "" : editing.getTenGoi(), 22);
        JSpinner spnGia = new JSpinner(new SpinnerNumberModel(isNew ? 1_500_000L : editing.getGiaGoi(), 100_000L, 500_000_000L, 100_000L));
        JSpinner spnAnh = new JSpinner(new SpinnerNumberModel(isNew ? 15 : editing.getSoAnhChinhSua(), 0, 500, 5));
        JComboBox<String> cboTT = new JComboBox<>(new String[]{"Đang kinh doanh", "Ngừng sử dụng"});
        if (!isNew) cboTT.setSelectedItem(editing.getTrangThai());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        addFormRow(form, g, 0, "Mã gói chụp:", txtMa);
        addFormRow(form, g, 1, "Tên gói chụp:", txtTen);
        addFormRow(form, g, 2, "Giá gói (VNĐ):", spnGia);
        addFormRow(form, g, 3, "Số ảnh chỉnh sửa:", spnAnh);
        addFormRow(form, g, 4, "Trạng thái:", cboTT);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btns.setBackground(UITheme.CONTENT_BG);
        JButton btnCancel = UITheme.createButton("Hủy", UITheme.MUTED_TEXT);
        JButton btnSave = UITheme.createButton(isNew ? "Thêm gói" : "Lưu thay đổi", UITheme.PRIMARY);
        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            try {
                GoiChup goi = new GoiChup(
                    txtMa.getText().trim(),
                    txtTen.getText().trim(),
                    ((Number) spnGia.getValue()).longValue(),
                    (Integer) spnAnh.getValue(),
                    (String) cboTT.getSelectedItem()
                );
                if (isNew) goiChupDAO.insert(goi);
                else goiChupDAO.update(goi);
                loadData();
                JOptionPane.showMessageDialog(dlg, isNew ? "Thêm gói chụp thành công!" : "Cập nhật gói chụp thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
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

    private void deleteOrDisableSelectedGoi() {
        GoiChup goi = getSelectedGoiChup();
        if (goi == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
            "Xóa hoặc ngừng sử dụng gói chụp '" + goi.getTenGoi() + "' (" + goi.getMaGoi() + ")?\n"
            + "(Nếu gói đã có đơn hàng, hệ thống sẽ tự chuyển sang trạng thái 'Ngừng sử dụng')",
            "Xác nhận thao tác", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        String resultMsg = goiChupDAO.xoaHoacNgungSuDung(goi.getMaGoi());
        loadData();
        JOptionPane.showMessageDialog(this, resultMsg, "Kết quả xử lý", JOptionPane.INFORMATION_MESSAGE);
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
