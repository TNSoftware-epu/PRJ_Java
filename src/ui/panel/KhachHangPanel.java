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

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Phân hệ 3: Quản lý Khách hàng (CRUD, Xem chi tiết, tìm kiếm realtime,
 * kiểm tra SĐT + tùy chọn tạo kèm đơn hàng ngay theo SD Hình 2.14, chặn xóa nếu có đơn hàng).
 */
public class KhachHangPanel extends JPanel {

    private static final DateTimeFormatter INPUT_DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final KhachHangDAO khachHangDAO = new KhachHangDAO();
    private final DonHangDAO donHangDAO = new DonHangDAO();
    private final GoiChupDAO goiChupDAO = new GoiChupDAO();
    private final PhongConceptDAO phongDAO = new PhongConceptDAO();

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
        JTextField txtSearch = new JTextField(22);
        txtSearch.setFont(UITheme.FONT_REGULAR);
        searchBox.add(lblSearch);
        searchBox.add(txtSearch);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnBar.setOpaque(false);
        JButton btnAdd = UITheme.createButton("+ Thêm khách hàng", UITheme.PRIMARY);
        JButton btnDetail = UITheme.createButton("Xem chi tiết", new Color(14, 116, 144));
        JButton btnEdit = UITheme.createButton("Sửa thông tin", UITheme.SUCCESS);
        JButton btnDel = UITheme.createButton("Xóa khách hàng", UITheme.DANGER);
        JButton btnReload = UITheme.createButton("Tải lại", UITheme.MUTED_TEXT);

        btnAdd.addActionListener(e -> openKhachHangDialog(null));
        btnDetail.addActionListener(e -> openDetailDialog());
        btnEdit.addActionListener(e -> {
            KhachHang kh = getSelectedKhachHang();
            if (kh != null) openKhachHangDialog(kh);
        });
        btnDel.addActionListener(e -> deleteSelectedKhachHang());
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

    private void openDetailDialog() {
        KhachHang kh = getSelectedKhachHang();
        if (kh == null) return;
        long soDon = donHangDAO.getAll().stream().filter(d -> d.getMaKH().equalsIgnoreCase(kh.getMaKH())).count();

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Chi tiết Khách hàng — " + kh.getMaKH(), Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(18, 22, 12, 22));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 12);
        g.anchor = GridBagConstraints.WEST;

        addDetailRow(form, g, 0, "Mã khách hàng:", kh.getMaKH());
        addDetailRow(form, g, 1, "Họ và tên:", kh.getHoTen());
        addDetailRow(form, g, 2, "Số điện thoại:", kh.getSdt());
        addDetailRow(form, g, 3, "Email:", kh.getEmail().isEmpty() ? "(Chưa cập nhật)" : kh.getEmail());
        addDetailRow(form, g, 4, "Địa chỉ:", kh.getDiaChi().isEmpty() ? "(Chưa cập nhật)" : kh.getDiaChi());
        addDetailRow(form, g, 5, "Số đơn hàng đã đặt:", soDon + " đơn");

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

    private void openKhachHangDialog(KhachHang editing) {
        boolean isNew = (editing == null);
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, isNew ? "Thêm khách hàng mới" : "Cập nhật thông tin khách hàng", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        final boolean[] existingFound = {false};

        JTextField txtMa = new JTextField(isNew ? "KH0" + (model.getRowCount() + 1) : editing.getMaKH(), 20);
        txtMa.setEditable(isNew);
        JTextField txtTen = new JTextField(isNew ? "" : editing.getHoTen(), 20);
        JTextField txtSdt = new JTextField(isNew ? "" : editing.getSdt(), 14);
        JTextField txtEmail = new JTextField(isNew ? "" : editing.getEmail(), 20);
        JTextField txtDiaChi = new JTextField(isNew ? "" : editing.getDiaChi(), 20);

        // Nút Kiểm tra SĐT theo luồng SD Hình 2.14 (nếu tồn tại -> nạp KH để cập nhật & tạo đơn)
        JPanel sdtRow = new JPanel(new BorderLayout(6, 0));
        sdtRow.setOpaque(false);
        sdtRow.add(txtSdt, BorderLayout.CENTER);
        if (isNew) {
            JButton btnCheckSdt = UITheme.createButton("Kiểm tra SĐT", UITheme.WARNING);
            btnCheckSdt.addActionListener(e -> {
                KhachHang found = khachHangDAO.findBySdt(txtSdt.getText().trim());
                if (found != null) {
                    existingFound[0] = true;
                    txtMa.setText(found.getMaKH());
                    txtMa.setEditable(false);
                    txtTen.setText(found.getHoTen());
                    txtEmail.setText(found.getEmail() != null ? found.getEmail() : "");
                    txtDiaChi.setText(found.getDiaChi() != null ? found.getDiaChi() : "");
                    JOptionPane.showMessageDialog(dlg,
                        "Đã tìm thấy khách hàng '" + found.getHoTen() + "' (" + found.getMaKH() + ").\n"
                        + "Bạn có thể cập nhật thông tin và tích 'Tạo kèm đơn hàng ngay' bên dưới.",
                        "SĐT đã tồn tại", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    existingFound[0] = false;
                    txtMa.setEditable(true);
                    JOptionPane.showMessageDialog(dlg, "Số điện thoại chưa có trong hệ thống. Bạn có thể tạo khách hàng mới.", "Chưa tồn tại", JOptionPane.INFORMATION_MESSAGE);
                }
            });
            sdtRow.add(btnCheckSdt, BorderLayout.EAST);
        }

        // Khu vực tùy chọn Tạo kèm đơn hàng ngay (khớp SD Hình 2.14)
        JCheckBox chkOrder = new JCheckBox("Tạo kèm đơn hàng ngay cho khách hàng này");
        chkOrder.setBackground(Color.WHITE);
        JTextField txtMaDH = new JTextField("DH0" + (donHangDAO.getAll().size() + 1), 18);
        List<GoiChup> gcList = goiChupDAO.getAll();
        JComboBox<GoiChup> cboGoi = new JComboBox<>(gcList.toArray(new GoiChup[0]));
        List<PhongConcept> pcList = phongDAO.getAll();
        JComboBox<PhongConcept> cboPhong = new JComboBox<>(pcList.toArray(new PhongConcept[0]));
        JTextField txtNgayChup = new JTextField(LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).format(INPUT_DT_FMT), 18);
        JSpinner spnCoc = new JSpinner(new SpinnerNumberModel(500_000L, 0L, 500_000_000L, 100_000L));

        JPanel orderPanel = new JPanel(new GridBagLayout());
        orderPanel.setBackground(UITheme.CONTENT_BG);
        orderPanel.setBorder(BorderFactory.createTitledBorder("Thông tin đơn hàng đi kèm"));
        GridBagConstraints og = new GridBagConstraints();
        og.insets = new Insets(4, 6, 4, 6);
        og.anchor = GridBagConstraints.WEST;
        addFormRow(orderPanel, og, 0, "Mã đơn hàng:", txtMaDH);
        addFormRow(orderPanel, og, 1, "Gói chụp:", cboGoi);
        addFormRow(orderPanel, og, 2, "Phòng Concept:", cboPhong);
        addFormRow(orderPanel, og, 3, "Ngày chụp (yyyy-MM-dd HH:mm):", txtNgayChup);
        addFormRow(orderPanel, og, 4, "Tiền đặt cọc (VNĐ):", spnCoc);
        orderPanel.setVisible(false);

        chkOrder.addActionListener(e -> {
            orderPanel.setVisible(chkOrder.isSelected());
            dlg.pack();
        });

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 20, 10, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        addFormRow(form, g, 0, "Mã khách hàng:", txtMa);
        addFormRow(form, g, 1, "Số điện thoại:", sdtRow);
        addFormRow(form, g, 2, "Họ và tên:", txtTen);
        addFormRow(form, g, 3, "Email:", txtEmail);
        addFormRow(form, g, 4, "Địa chỉ:", txtDiaChi);

        if (isNew) {
            g.gridx = 0; g.gridy = 5; g.gridwidth = 2; g.fill = GridBagConstraints.HORIZONTAL;
            form.add(chkOrder, g);
            g.gridy = 6;
            form.add(orderPanel, g);
        }

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btns.setBackground(UITheme.CONTENT_BG);
        JButton btnCancel = UITheme.createButton("Hủy", UITheme.MUTED_TEXT);
        JButton btnSave = UITheme.createButton(isNew ? "Lưu thông tin" : "Lưu thay đổi", UITheme.PRIMARY);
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
                if (isNew && !existingFound[0]) {
                    khachHangDAO.insert(kh);
                } else {
                    khachHangDAO.update(kh);
                }
                if (isNew && chkOrder.isSelected()) {
                    GoiChup gc = (GoiChup) cboGoi.getSelectedItem();
                    PhongConcept pc = (PhongConcept) cboPhong.getSelectedItem();
                    LocalDateTime ngay = LocalDateTime.parse(txtNgayChup.getText().trim(), INPUT_DT_FMT);
                    long coc = ((Number) spnCoc.getValue()).longValue();
                    String tt = coc > 0 ? "Đã đặt cọc" : "Chờ chụp";
                    donHangDAO.insert(new DonHang(
                        txtMaDH.getText().trim(), kh.getMaKH(), pc.getMaPhong(), gc.getMaGoi(),
                        ngay, gc.getGiaGoi(), coc, tt
                    ));
                }
                loadData();
                JOptionPane.showMessageDialog(dlg, "Lưu thông tin khách hàng thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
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
        g.gridwidth = 1;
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
