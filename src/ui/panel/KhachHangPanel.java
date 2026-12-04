package ui.panel;

import dao.KhachHangDAO;
import model.KhachHang;
import ui.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Phân hệ 3: Quản lý Khách hàng (CRUD, tìm kiếm realtime theo tên/SĐT,
 * validate SĐT Việt Nam & chặn xóa nếu khách hàng đang có đơn hàng).
 */
public class KhachHangPanel extends JPanel {

    private final KhachHangDAO khachHangDAO = new KhachHangDAO();

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Mã KH", "Họ và tên", "Số điện thoại", "Email", "Địa chỉ"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public KhachHangPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.CONTENT_BG);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblTitle = new JLabel("Quản lý Khách hàng");
        lblTitle.setFont(UITheme.FONT_TITLE);
        add(lblTitle, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchBox.setOpaque(false);
        JLabel lblSearch = new JLabel("Tìm theo tên / SĐT:");
        lblSearch.setFont(UITheme.FONT_BOLD);
        JTextField txtSearch = new JTextField(24);
        txtSearch.setFont(UITheme.FONT_REGULAR);
        searchBox.add(lblSearch);
        searchBox.add(txtSearch);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnBar.setOpaque(false);
        JButton btnAdd = UITheme.createButton("+ Thêm khách hàng", UITheme.PRIMARY);
        JButton btnEdit = UITheme.createButton("Sửa thông tin", UITheme.SUCCESS);
        JButton btnDel = UITheme.createButton("Xóa khách hàng", UITheme.DANGER);
        JButton btnReload = UITheme.createButton("Tải lại", UITheme.MUTED_TEXT);

        btnAdd.addActionListener(e -> openKhachHangDialog(null));
        btnEdit.addActionListener(e -> {
            KhachHang kh = getSelectedKhachHang();
            if (kh != null) openKhachHangDialog(kh);
        });
        btnDel.addActionListener(e -> deleteSelectedKhachHang());
        btnReload.addActionListener(e -> loadData());

        btnBar.add(btnAdd);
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
        for (KhachHang kh : khachHangDAO.getAll()) {
            model.addRow(new Object[]{
                kh.getMaKH(), kh.getHoTen(), kh.getSdt(),
                kh.getEmail() != null ? kh.getEmail() : "",
                kh.getDiaChi() != null ? kh.getDiaChi() : ""
            });
        }
    }

    private KhachHang getSelectedKhachHang() {
        int vr = table.getSelectedRow();
        if (vr < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một khách hàng trong bảng.", "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int r = table.convertRowIndexToModel(vr);
        return new KhachHang(
            (String) model.getValueAt(r, 0),
            (String) model.getValueAt(r, 1),
            (String) model.getValueAt(r, 2),
            (String) model.getValueAt(r, 3),
            (String) model.getValueAt(r, 4)
        );
    }

    private void openKhachHangDialog(KhachHang editing) {
        boolean isNew = (editing == null);
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, isNew ? "Thêm khách hàng mới" : "Cập nhật thông tin khách hàng", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JTextField txtMa = new JTextField(isNew ? "KH0" + (model.getRowCount() + 1) : editing.getMaKH(), 22);
        txtMa.setEditable(isNew);
        JTextField txtTen = new JTextField(isNew ? "" : editing.getHoTen(), 22);
        JTextField txtSdt = new JTextField(isNew ? "" : editing.getSdt(), 22);
        JTextField txtEmail = new JTextField(isNew ? "" : editing.getEmail(), 22);
        JTextField txtDiaChi = new JTextField(isNew ? "" : editing.getDiaChi(), 22);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        addFormRow(form, g, 0, "Mã khách hàng:", txtMa);
        addFormRow(form, g, 1, "Họ và tên:", txtTen);
        addFormRow(form, g, 2, "Số điện thoại:", txtSdt);
        addFormRow(form, g, 3, "Email:", txtEmail);
        addFormRow(form, g, 4, "Địa chỉ:", txtDiaChi);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btns.setBackground(UITheme.CONTENT_BG);
        JButton btnCancel = UITheme.createButton("Hủy", UITheme.MUTED_TEXT);
        JButton btnSave = UITheme.createButton(isNew ? "Thêm khách hàng" : "Lưu thay đổi", UITheme.PRIMARY);
        btnCancel.addActionListener(e -> dlg.dispose());
        btnSave.addActionListener(e -> {
            try {
                KhachHang kh = new KhachHang(
                    txtMa.getText().trim(),
                    txtTen.getText().trim(),
                    txtSdt.getText().trim(),
                    txtEmail.getText().trim(),
                    txtDiaChi.getText().trim()
                );
                if (isNew) khachHangDAO.insert(kh);
                else khachHangDAO.update(kh);
                loadData();
                JOptionPane.showMessageDialog(dlg, isNew ? "Thêm khách hàng thành công!" : "Cập nhật khách hàng thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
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

    private void deleteSelectedKhachHang() {
        KhachHang kh = getSelectedKhachHang();
        if (kh == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc chắn muốn xóa khách hàng '" + kh.getHoTen() + "' (" + kh.getMaKH() + ")?",
            "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        try {
            khachHangDAO.delete(kh.getMaKH());
            loadData();
            JOptionPane.showMessageDialog(this, "Đã xóa khách hàng thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể xóa khách hàng", JOptionPane.ERROR_MESSAGE);
        }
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
}
