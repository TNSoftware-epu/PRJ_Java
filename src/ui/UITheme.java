package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.regex.Pattern;

/**
 * Tiện ích cấu hình giao diện thống nhất (Font UTF-8, màu sắc, nút bấm, TableRowSorter).
 */
public final class UITheme {

    public static final Color SIDEBAR_BG     = new Color(30, 41, 59);
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);
    public static final Color SIDEBAR_HOVER  = new Color(51, 65, 85);
    public static final Color CONTENT_BG     = new Color(248, 250, 252);
    public static final Color CARD_BG        = Color.WHITE;
    public static final Color PRIMARY        = new Color(37, 99, 235);
    public static final Color SUCCESS        = new Color(22, 163, 74);
    public static final Color WARNING        = new Color(217, 119, 6);
    public static final Color DANGER         = new Color(220, 38, 38);
    public static final Color MUTED_TEXT     = new Color(100, 116, 139);
    public static final Color BORDER_COLOR   = new Color(226, 232, 240);

    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE= new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD    = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 12);

    private UITheme() {
    }

    public static void applyGlobalLookAndFeel() {
        try {
            // Ưu tiên nạp FlatLaf nếu đã thêm flatlaf-*.jar vào classpath/lib
            Class<?> flatLaf = Class.forName("com.formdev.flatlaf.FlatLightLaf");
            flatLaf.getMethod("setup").invoke(null);
        } catch (Exception ignored) {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ex) {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored2) {
                }
            }
        }
        // Đồng bộ font Segoe UI hỗ trợ đầy đủ tiếng Việt UTF-8
        var keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object val = UIManager.get(key);
            if (val instanceof Font) {
                UIManager.put(key, FONT_REGULAR);
            }
        }
    }

    public static JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        styleActionButton(btn);
        return btn;
    }

    /** Chuẩn hóa padding nút tương thích cả FlatLaf lẫn Nimbus (không bị cắt chữ "..."). */
    public static void styleActionButton(JButton btn) {
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setMargin(new Insets(6, 12, 6, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(BORDER_COLOR);
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setReorderingAllowed(false);
    }

    /**
     * Gắn bộ lọc tìm kiếm realtime (TableRowSorter) vào JTable khi người dùng gõ vào JTextField.
     */
    public static TableRowSorter<DefaultTableModel> attachSearchFilter(JTable table, DefaultTableModel model, JTextField txtSearch) {
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            private void filter() {
                String kw = txtSearch.getText().trim();
                if (kw.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(kw)));
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { filter(); }
            @Override public void removeUpdate(DocumentEvent e) { filter(); }
            @Override public void changedUpdate(DocumentEvent e) { filter(); }
        });
        return sorter;
    }

    /**
     * Thêm 1 dòng label + control chuẩn GridBagLayout dùng chung cho tất cả các dialog.
     */
    public static void addFormRow(JPanel panel, GridBagConstraints g, int row, String label, JComponent comp) {
        g.gridwidth = 1;
        g.gridx = 0;
        g.gridy = row;
        g.fill = GridBagConstraints.NONE;
        g.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_BOLD);
        panel.add(lbl, g);

        g.gridx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        comp.setFont(FONT_REGULAR);
        panel.add(comp, g);
    }

    /**
     * Thêm 1 dòng hiển thị chi tiết (read-only) chuẩn GridBagLayout.
     */
    public static void addDetailRow(JPanel panel, GridBagConstraints g, int row, String label, String value) {
        g.gridwidth = 1;
        g.gridx = 0;
        g.gridy = row;
        g.weightx = 0;
        JLabel k = new JLabel(label);
        k.setFont(FONT_BOLD);
        k.setForeground(MUTED_TEXT);
        panel.add(k, g);

        g.gridx = 1;
        g.weightx = 1;
        JLabel v = new JLabel(value == null || value.isBlank() ? "(Chưa cập nhật)" : value);
        v.setFont(FONT_REGULAR);
        panel.add(v, g);
    }

    /**
     * Sinh mã tự động theo MAX ID hiện có (VD: DH01..DH09 -> DH10, tránh trùng khi xóa dòng ở giữa).
     */
    public static String nextCode(String prefix, DefaultTableModel model, int colIndex) {
        int max = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            Object val = model.getValueAt(i, colIndex);
            if (val != null) {
                max = Math.max(max, extractTrailingNumber(prefix, val.toString()));
            }
        }
        return String.format("%s%02d", prefix, max + 1);
    }

    public static String nextCode(String prefix, java.util.Collection<String> existingIds) {
        int max = 0;
        if (existingIds != null) {
            for (String id : existingIds) {
                if (id != null) {
                    max = Math.max(max, extractTrailingNumber(prefix, id));
                }
            }
        }
        return String.format("%s%02d", prefix, max + 1);
    }

    private static int extractTrailingNumber(String prefix, String code) {
        String c = code.trim().toUpperCase();
        String p = prefix.toUpperCase();
        if (!c.startsWith(p)) return 0;
        try {
            return Integer.parseInt(c.substring(p.length()));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
