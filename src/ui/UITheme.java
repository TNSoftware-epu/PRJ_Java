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
}
