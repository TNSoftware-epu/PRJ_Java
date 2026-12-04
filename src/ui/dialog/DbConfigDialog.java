package ui.dialog;

import database.DBConnection;
import ui.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * JDialog cấu hình thông số kết nối Microsoft SQL Server 2022 ngay từ màn hình Đăng nhập.
 */
public class DbConfigDialog extends JDialog {

    private final JTextField txtHost = new JTextField(DBConnection.getHost(), 20);
    private final JTextField txtPort = new JTextField(DBConnection.getPort(), 20);
    private final JTextField txtDb = new JTextField(DBConnection.getDatabaseName(), 20);
    private final JTextField txtUser = new JTextField(DBConnection.getUser(), 20);
    private final JPasswordField txtPass = new JPasswordField(DBConnection.getPassword(), 20);

    public DbConfigDialog(Window owner) {
        super(owner, "Cấu hình kết nối SQL Server 2022", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(18, 20, 18, 20));
        root.setBackground(Color.WHITE);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        addRow(grid, g, 0, "Máy chủ (Host):", txtHost);
        addRow(grid, g, 1, "Cổng (Port):", txtPort);
        addRow(grid, g, 2, "Tên CSDL (Database):", txtDb);
        addRow(grid, g, 3, "Tài khoản SQL:", txtUser);
        addRow(grid, g, 4, "Mật khẩu SQL:", txtPass);
        root.add(grid, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton btnTest = UITheme.createButton("Kiểm tra kết nối", UITheme.WARNING);
        JButton btnSave = UITheme.createButton("Lưu cấu hình", UITheme.PRIMARY);
        JButton btnClose = UITheme.createButton("Đóng", UITheme.MUTED_TEXT);

        btnTest.addActionListener(e -> {
            applyFields();
            if (DBConnection.testConnection()) {
                DBConnection.setDemoMode(false);
                JOptionPane.showMessageDialog(this, "Kết nối Microsoft SQL Server thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Không thể kết nối SQL Server.\nHãy kiểm tra dịch vụ SQL Server, cổng 1433, thư viện mssql-jdbc hoặc bật Chế độ Demo.",
                    "Kết nối thất bại", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnSave.addActionListener(e -> {
            applyFields();
            JOptionPane.showMessageDialog(this, "Đã lưu cấu hình kết nối DB.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        });
        btnClose.addActionListener(e -> dispose());

        actions.add(btnTest);
        actions.add(btnSave);
        actions.add(btnClose);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setLocationRelativeTo(owner);
    }

    private void applyFields() {
        DBConnection.configure(
            txtHost.getText(),
            txtPort.getText(),
            txtDb.getText(),
            txtUser.getText(),
            new String(txtPass.getPassword())
        );
    }

    private void addRow(JPanel panel, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridx = 0; g.gridy = row; g.fill = GridBagConstraints.NONE; g.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_BOLD);
        panel.add(lbl, g);

        g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        field.setFont(UITheme.FONT_REGULAR);
        panel.add(field, g);
    }
}
