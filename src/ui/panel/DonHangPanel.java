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
    private final JTable table = new JTable(model);

    public DonHangPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.CONTENT_BG);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblTitle = new JLabel("Quản lý Đơn hàng dịch vụ");
        lblTitle.setFont(UITheme.FONT_TITLE);
        add(lblTitle, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchBox.setOpaque(false);
        JLabel lblSearch = new JLabel("Tìm đơn hàng:");
        lblSearch.setFont(UITheme.FONT_BOLD);
        JTextField txtSearch = new JTextField(22);
        txtSearch.setFont(UITheme.FONT_REGULAR);
        searchBox.add(lblSearch);
        searchBox.add(txtSearch);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnBar.setOpaque(false);
        JButton btnAdd = UITheme.createButton("+ Tạo đơn", UITheme.PRIMARY);
        JButton btnDetail = UITheme.createButton("Xem chi tiết", new Color(14, 116, 144));
        JButton btnEdit = UITheme.createButton("Sửa đơn", UITheme.SUCCESS);
        JButton btnCancel = UITheme.createButton("Hủy đơn", UITheme.DANGER);
        JButton btnReload = UITheme.createButton("Tải lại", UITheme.MUTED_TEXT);

        btnAdd.addActionListener(e -> openDonHangDialog(null));
        btnDetail.addActionListener(e -> openDetailDialog());
        btnEdit.addActionListener(e -> {
            DonHang dh = getSelectedDonHang();
            if (dh == null) return;
            if ("Đã hoàn tất".equalsIgnoreCase(dh.getTrangThai())) {
                JOptionPane.showMessageDialog(this,
                    "Không thể sửa đơn hàng '" + dh.getMaDH() + "' vì đơn đã ở trạng thái 'Đã hoàn tất'.",
                    "Không được phép sửa", JOptionPane.WARNING_MESSAGE);
                return;
            }
            openDonHangDialog(dh);
        });
        btnCancel.addActionListener(e -> cancelSelectedDonHang());
        btnReload.addActionListener(e -> loadData());

        btnBar.add(btnAdd);
        btnBar.add(btnDetail);
        btnBar.add(btnEdit);
        btnBar.add(btnCancel);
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
        int vr = table.getSelectedRow();
        if (vr < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một đơn hàng trong bảng.", "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String maDH = (String) model.getValueAt(table.convertRowIndexToModel(vr), 0);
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
