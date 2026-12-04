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
    private final JTable table = new JTable(model);

    public GoiChupPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.CONTENT_BG);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblTitle = new JLabel("Quản lý Dịch vụ (Gói chụp)");
        lblTitle.setFont(UITheme.FONT_TITLE);
        add(lblTitle, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchBox.setOpaque(false);
        JLabel lblSearch = new JLabel("Tìm gói chụp:");
        lblSearch.setFont(UITheme.FONT_BOLD);
        JTextField txtSearch = new JTextField(22);
        txtSearch.setFont(UITheme.FONT_REGULAR);
        searchBox.add(lblSearch);
        searchBox.add(txtSearch);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnBar.setOpaque(false);
        JButton btnAdd = UITheme.createButton("+ Thêm gói", UITheme.PRIMARY);
        JButton btnDetail = UITheme.createButton("Xem chi tiết", new Color(14, 116, 144));
        JButton btnEdit = UITheme.createButton("Sửa gói", UITheme.SUCCESS);
        JButton btnDel = UITheme.createButton("Xóa / Ngừng sử dụng", UITheme.DANGER);
        JButton btnReload = UITheme.createButton("Tải lại", UITheme.MUTED_TEXT);

        btnAdd.addActionListener(e -> openGoiChupDialog(null));
        btnDetail.addActionListener(e -> openDetailDialog());
        btnEdit.addActionListener(e -> {
            GoiChup g = getSelectedGoiChup();
            if (g != null) openGoiChupDialog(g);
        });
        btnDel.addActionListener(e -> deleteOrDisableSelectedGoi());
        btnReload.addActionListener(e -> loadData());

        btnBar.add(btnAdd);
        btnBar.add(btnDetail);
        btnBar.add(btnEdit);
        btnBar.add(btnDel);
        btnBar.add(btnReload);

        topBar.add(searchBox, BorderLayout.WEST);
        topBar.add(btnBar, BorderLayout.EAST);
        card.add(topBar, BorderLayout.NORTH);

        UITheme.styleTable(table);
        UITheme.attachSearchFilter(table, model, txtSearch);
        card.add(new JScrollPane(table), BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
        loadData();
    }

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
        int vr = table.getSelectedRow();
        if (vr < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một gói chụp trong bảng.", "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String maGoi = (String) model.getValueAt(table.convertRowIndexToModel(vr), 0);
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
