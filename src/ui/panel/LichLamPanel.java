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

    private final JComboBox<Object> cboFilterNV = new JComboBox<>();
    private final JTextField txtFilterDate = new JTextField(10);

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Mã lịch", "Mã NV", "Nhân viên", "Mã ĐH", "Ngày làm", "Ca làm", "Đổi ca"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public LichLamPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.CONTENT_BG);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblTitle = new JLabel("Quản lý Lịch làm việc & Duyệt đổi ca");
        lblTitle.setFont(UITheme.FONT_TITLE);
        add(lblTitle, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        // Thanh lọc + tìm kiếm realtime + nút nghiệp vụ
        JPanel topWrapper = new JPanel(new GridLayout(2, 1, 0, 8));
        topWrapper.setOpaque(false);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterRow.setOpaque(false);
        reloadFilterCombo();
        txtFilterDate.setToolTipText("Định dạng YYYY-MM-DD (để trống nếu xem tất cả ngày)");
        JButton btnFilter = UITheme.createButton("Lọc lịch", UITheme.PRIMARY);
        JButton btnClearFilter = UITheme.createButton("Xem tất cả", UITheme.MUTED_TEXT);
        JTextField txtSearch = new JTextField(16);

        btnFilter.addActionListener(e -> applyDbFilter());
        btnClearFilter.addActionListener(e -> {
            cboFilterNV.setSelectedIndex(0);
            txtFilterDate.setText("");
            loadData(null, null);
        });

        filterRow.add(new JLabel("Nhân viên:"));
        filterRow.add(cboFilterNV);
        filterRow.add(new JLabel("Ngày (YYYY-MM-DD):"));
        filterRow.add(txtFilterDate);
        filterRow.add(btnFilter);
        filterRow.add(btnClearFilter);
        filterRow.add(new JLabel("  Tìm nhanh:"));
        filterRow.add(txtSearch);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        JButton btnAdd = UITheme.createButton("+ Thêm lịch", UITheme.PRIMARY);
        JButton btnEdit = UITheme.createButton("Sửa lịch", UITheme.SUCCESS);
        JButton btnDel = UITheme.createButton("Xóa lịch", UITheme.DANGER);
        JButton btnApprove = UITheme.createButton("Duyệt đổi ca", new Color(14, 116, 144));
        JButton btnReject = UITheme.createButton("Từ chối đổi ca", UITheme.WARNING);

        btnAdd.addActionListener(e -> openLichLamDialog(null));
        btnEdit.addActionListener(e -> {
            LichLam ll = getSelectedLichLam();
            if (ll != null) openLichLamDialog(ll);
        });
        btnDel.addActionListener(e -> deleteSelectedLichLam());
        btnApprove.addActionListener(e -> processDoiCa("Đã duyệt"));
        btnReject.addActionListener(e -> processDoiCa("Từ chối"));

        btnRow.add(btnAdd);
        btnRow.add(btnEdit);
        btnRow.add(btnDel);
        btnRow.add(btnApprove);
        btnRow.add(btnReject);

        topWrapper.add(filterRow);
        topWrapper.add(btnRow);
        card.add(topWrapper, BorderLayout.NORTH);

        UITheme.styleTable(table);
        UITheme.attachSearchFilter(table, model, txtSearch);
        card.add(new JScrollPane(table), BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
        loadData(null, null);
    }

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
        int vr = table.getSelectedRow();
        if (vr < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một lịch làm trong bảng.", "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String maLich = (String) model.getValueAt(table.convertRowIndexToModel(vr), 0);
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
}
