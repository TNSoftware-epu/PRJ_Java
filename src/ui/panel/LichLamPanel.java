package ui.panel;

import dao.DonHangDAO;
import dao.LichLamDAO;
import dao.NhanVienDAO;
import model.DonHang;
import model.LichLam;
import model.NhanVien;
import ui.UITheme;
import ui.dialog.PasswordConfirmDialog;
import util.FormatUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Phân hệ 5: Quản lý Lịch làm nhân viên & Duyệt đổi ca.
 * Lọc theo nhân viên/ngày, kiểm tra trùng ca, xóa yêu cầu xác thực mật khẩu QL Studio,
 * duyệt yêu cầu đổi ca (Chờ duyệt -> Đã duyệt / Từ chối).
 */
public class LichLamPanel extends JPanel {

    private static final String[] CA_LAM = {"Ca sáng (08h-12h)", "Ca chiều (13h-17h)", "Ca tối (18h-21h)"};
    private static final String[] DOI_CA = {"Không", "Chờ duyệt", "Đã duyệt", "Từ chối"};

    private final LichLamDAO lichLamDAO = new LichLamDAO();
    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private final DonHangDAO donHangDAO = new DonHangDAO();

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Mã lịch", "Mã NV", "Nhân viên", "Mã ĐH", "Ngày làm", "Ca làm", "Đổi ca"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public LichLamPanel() {
        initComponents();
        postInit();
    }

    private void postInit() {
        setBorder(new EmptyBorder(18, 20, 18, 20));
        pnlCard.setBorder(new EmptyBorder(14, 14, 14, 14));
        txtFilterDate.setToolTipText("Định dạng YYYY-MM-DD (để trống nếu xem tất cả ngày)");
        for (JButton b : new JButton[]{btnFilter, btnClearFilter, btnAdd, btnEdit, btnDel, btnApprove, btnReject}) {
            b.setFocusPainted(false);
            b.setOpaque(true);
            b.setBorderPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        reloadFilterCombo();
        tblData.setModel(model);
        UITheme.styleTable(tblData);
        UITheme.attachSearchFilter(tblData, model, txtSearch);
        loadData(null, null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        pnlCard = new javax.swing.JPanel();
        pnlTopWrapper = new javax.swing.JPanel();
        pnlFilterRow = new javax.swing.JPanel();
        lblNV = new javax.swing.JLabel();
        cboFilterNV = new javax.swing.JComboBox<>();
        lblDate = new javax.swing.JLabel();
        txtFilterDate = new javax.swing.JTextField();
        btnFilter = new javax.swing.JButton();
        btnClearFilter = new javax.swing.JButton();
        lblQuick = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        pnlBtnRow = new javax.swing.JPanel();
        btnAdd = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnDel = new javax.swing.JButton();
        btnApprove = new javax.swing.JButton();
        btnReject = new javax.swing.JButton();
        scrollPane = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();

        setBackground(new java.awt.Color(248, 250, 252));
        setLayout(new java.awt.BorderLayout(12, 12));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Quản lý Lịch làm việc & Duyệt đổi ca");
        add(lblTitle, java.awt.BorderLayout.NORTH);

        pnlCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlCard.setLayout(new java.awt.BorderLayout(10, 10));

        pnlTopWrapper.setOpaque(false);
        pnlTopWrapper.setLayout(new java.awt.GridLayout(2, 1, 0, 8));

        pnlFilterRow.setOpaque(false);
        pnlFilterRow.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));

        lblNV.setText("Nhân viên:");
        pnlFilterRow.add(lblNV);

        pnlFilterRow.add(cboFilterNV);

        lblDate.setText("Ngày (YYYY-MM-DD):");
        pnlFilterRow.add(lblDate);

        txtFilterDate.setColumns(10);
        pnlFilterRow.add(txtFilterDate);

        btnFilter.setBackground(new java.awt.Color(37, 99, 235));
        btnFilter.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnFilter.setForeground(new java.awt.Color(255, 255, 255));
        btnFilter.setText("Lọc lịch");
        btnFilter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFilterActionPerformed(evt);
            }
        });
        pnlFilterRow.add(btnFilter);

        btnClearFilter.setBackground(new java.awt.Color(100, 116, 139));
        btnClearFilter.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnClearFilter.setForeground(new java.awt.Color(255, 255, 255));
        btnClearFilter.setText("Xem tất cả");
        btnClearFilter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearFilterActionPerformed(evt);
            }
        });
        pnlFilterRow.add(btnClearFilter);

        lblQuick.setText("  Tìm nhanh:");
        pnlFilterRow.add(lblQuick);

        txtSearch.setColumns(14);
        pnlFilterRow.add(txtSearch);

        pnlTopWrapper.add(pnlFilterRow);

        pnlBtnRow.setOpaque(false);
        pnlBtnRow.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 5));

        btnAdd.setBackground(new java.awt.Color(37, 99, 235));
        btnAdd.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setText("+ Thêm lịch");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        pnlBtnRow.add(btnAdd);

        btnEdit.setBackground(new java.awt.Color(22, 163, 74));
        btnEdit.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnEdit.setForeground(new java.awt.Color(255, 255, 255));
        btnEdit.setText("Sửa lịch");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });
        pnlBtnRow.add(btnEdit);

        btnDel.setBackground(new java.awt.Color(220, 38, 38));
        btnDel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnDel.setForeground(new java.awt.Color(255, 255, 255));
        btnDel.setText("Xóa lịch");
        btnDel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDelActionPerformed(evt);
            }
        });
        pnlBtnRow.add(btnDel);

        btnApprove.setBackground(new java.awt.Color(14, 116, 144));
        btnApprove.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnApprove.setForeground(new java.awt.Color(255, 255, 255));
        btnApprove.setText("Duyệt đổi ca");
        btnApprove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnApproveActionPerformed(evt);
            }
        });
        pnlBtnRow.add(btnApprove);

        btnReject.setBackground(new java.awt.Color(217, 119, 6));
        btnReject.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnReject.setForeground(new java.awt.Color(255, 255, 255));
        btnReject.setText("Từ chối đổi ca");
        btnReject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectActionPerformed(evt);
            }
        });
        pnlBtnRow.add(btnReject);

        pnlTopWrapper.add(pnlBtnRow);

        pnlCard.add(pnlTopWrapper, java.awt.BorderLayout.NORTH);

        tblData.setRowHeight(30);
        scrollPane.setViewportView(tblData);

        pnlCard.add(scrollPane, java.awt.BorderLayout.CENTER);

        add(pnlCard, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFilterActionPerformed
        applyDbFilter();
    }//GEN-LAST:event_btnFilterActionPerformed

    private void btnClearFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearFilterActionPerformed
        cboFilterNV.setSelectedIndex(0);
        txtFilterDate.setText("");
        loadData(null, null);
    }//GEN-LAST:event_btnClearFilterActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        openLichLamDialog(null);
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        LichLam ll = getSelectedLichLam();
        if (ll != null) openLichLamDialog(ll);
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDelActionPerformed
        deleteSelectedLichLam();
    }//GEN-LAST:event_btnDelActionPerformed

    private void btnApproveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApproveActionPerformed
        processDoiCa("Đã duyệt");
    }//GEN-LAST:event_btnApproveActionPerformed

    private void btnRejectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectActionPerformed
        processDoiCa("Từ chối");
    }//GEN-LAST:event_btnRejectActionPerformed

    private void reloadFilterCombo() {
        cboFilterNV.removeAllItems();
        cboFilterNV.addItem("Tất cả nhân viên");
        for (NhanVien nv : nhanVienDAO.getAll()) {
            cboFilterNV.addItem(nv);
        }
    }

    private void applyDbFilter() {
        String maNV = null;
        if (cboFilterNV.getSelectedItem() instanceof NhanVien nv) {
            maNV = nv.getMaNV();
        }
        LocalDate ngay = null;
        String dateStr = txtFilterDate.getText().trim();
        if (!dateStr.isEmpty()) {
            try {
                ngay = LocalDate.parse(dateStr);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ngày lọc phải theo định dạng YYYY-MM-DD (VD: 2026-05-15).", "Sai định dạng ngày", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        loadData(maNV, ngay);
    }

    public void loadData(String maNV, LocalDate ngayLam) {
        model.setRowCount(0);
        for (LichLam ll : lichLamDAO.filter(maNV, ngayLam)) {
            model.addRow(new Object[]{
                ll.getMaLich(), ll.getMaNV(), ll.getHoTenNV(),
                ll.getMaDH(), FormatUtil.formatDate(ll.getNgayLam()),
                ll.getCaLam(), ll.getTrangThaiDoiCa()
            });
        }
    }

    private LichLam getSelectedLichLam() {
        int vr = tblData.getSelectedRow();
        if (vr < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một lịch làm trong bảng.", "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String maLich = (String) model.getValueAt(tblData.convertRowIndexToModel(vr), 0);
        return lichLamDAO.getAll().stream()
            .filter(l -> l.getMaLich().equalsIgnoreCase(maLich))
            .findFirst().orElse(null);
    }

    private void openLichLamDialog(LichLam editing) {
        boolean isNew = (editing == null);
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, isNew ? "Thêm lịch làm nhân viên" : "Sửa lịch làm — " + editing.getMaLich(), Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JTextField txtMa = new JTextField(isNew ? "LL0" + (model.getRowCount() + 1) : editing.getMaLich(), 20);
        txtMa.setEditable(isNew);

        List<NhanVien> nvList = nhanVienDAO.getAll();
        JComboBox<NhanVien> cboNV = new JComboBox<>(nvList.toArray(new NhanVien[0]));
        List<DonHang> dhList = donHangDAO.getAll();
        JComboBox<DonHang> cboDH = new JComboBox<>(dhList.toArray(new DonHang[0]));
        JTextField txtNgay = new JTextField(isNew ? LocalDate.now().plusDays(1).toString() : editing.getNgayLam().toString(), 20);
        JComboBox<String> cboCa = new JComboBox<>(CA_LAM);
        JComboBox<String> cboDoiCa = new JComboBox<>(DOI_CA);

        if (!isNew) {
            for (NhanVien nv : nvList) if (nv.getMaNV().equalsIgnoreCase(editing.getMaNV())) cboNV.setSelectedItem(nv);
            for (DonHang dh : dhList) if (dh.getMaDH().equalsIgnoreCase(editing.getMaDH())) cboDH.setSelectedItem(dh);
            cboCa.setSelectedItem(editing.getCaLam());
            cboDoiCa.setSelectedItem(editing.getTrangThaiDoiCa());
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        addFormRow(form, g, 0, "Mã lịch làm:", txtMa);
        addFormRow(form, g, 1, "Nhân viên:", cboNV);
        addFormRow(form, g, 2, "Đơn hàng phụ trách:", cboDH);
        addFormRow(form, g, 3, "Ngày làm (YYYY-MM-DD):", txtNgay);
        addFormRow(form, g, 4, "Ca làm việc:", cboCa);
        addFormRow(form, g, 5, "Trạng thái đổi ca:", cboDoiCa);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btns.setBackground(UITheme.CONTENT_BG);
        JButton btnCancel = UITheme.createButton("Hủy", UITheme.MUTED_TEXT);
        JButton btnSave = UITheme.createButton(isNew ? "Lưu lịch làm" : "Cập nhật", UITheme.PRIMARY);
        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            try {
                NhanVien nv = (NhanVien) cboNV.getSelectedItem();
                DonHang dh = (DonHang) cboDH.getSelectedItem();
                LocalDate ngay = LocalDate.parse(txtNgay.getText().trim());
                LichLam ll = new LichLam(
                    txtMa.getText().trim(), nv.getMaNV(), nv.getHoTen(), dh.getMaDH(),
                    ngay, (String) cboCa.getSelectedItem(), (String) cboDoiCa.getSelectedItem()
                );
                if (isNew) lichLamDAO.insert(ll);
                else lichLamDAO.update(ll);
                applyDbFilter();
                JOptionPane.showMessageDialog(dlg, isNew ? "Thêm lịch làm thành công!" : "Cập nhật lịch làm thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Không thể lưu lịch làm", JOptionPane.ERROR_MESSAGE);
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

    private void deleteSelectedLichLam() {
        LichLam ll = getSelectedLichLam();
        if (ll == null) return;
        // Luật nghiệp vụ bắt buộc: Xác thực lại mật khẩu QL Studio trước khi xóa lịch làm
        boolean ok = PasswordConfirmDialog.confirm(this,
            "Xóa lịch làm: <b>" + ll.getMaLich() + "</b> (" + ll.getHoTenNV() + " — " + FormatUtil.formatDate(ll.getNgayLam()) + " " + ll.getCaLam() + ")"
        );
        if (!ok) return;

        lichLamDAO.delete(ll.getMaLich());
        applyDbFilter();
        JOptionPane.showMessageDialog(this, "Đã xóa lịch làm '" + ll.getMaLich() + "' thành công.", "Thành công", JOptionPane.INFORMATION_MESSAGE);
    }

    private void processDoiCa(String trangThaiMoi) {
        LichLam ll = getSelectedLichLam();
        if (ll == null) return;
        if (!"Chờ duyệt".equalsIgnoreCase(ll.getTrangThaiDoiCa())) {
            JOptionPane.showMessageDialog(this,
                "Chỉ có thể duyệt các lịch đang ở trạng thái đổi ca 'Chờ duyệt' (hiện tại: '" + ll.getTrangThaiDoiCa() + "').",
                "Không có yêu cầu chờ duyệt", JOptionPane.WARNING_MESSAGE);
            return;
        }
        lichLamDAO.duyetDoiCa(ll.getMaLich(), trangThaiMoi);
        applyDbFilter();
        JOptionPane.showMessageDialog(this, "Đã chuyển trạng thái đổi ca lịch '" + ll.getMaLich() + "' sang '" + trangThaiMoi + "'.", "Thành công", JOptionPane.INFORMATION_MESSAGE);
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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnApprove;
    private javax.swing.JButton btnClearFilter;
    private javax.swing.JButton btnDel;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnFilter;
    private javax.swing.JButton btnReject;
    private javax.swing.JComboBox<Object> cboFilterNV;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblNV;
    private javax.swing.JLabel lblQuick;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBtnRow;
    private javax.swing.JPanel pnlCard;
    private javax.swing.JPanel pnlFilterRow;
    private javax.swing.JPanel pnlTopWrapper;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JTable tblData;
    private javax.swing.JTextField txtFilterDate;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
