package ui.dialog;

import ui.UITheme;
import util.SessionManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * JDialog dùng chung xác thực lại mật khẩu của QL Studio trước các thao tác xóa nhạy cảm
 * (xóa nhân viên, xóa lịch làm việc).
 */
public class PasswordConfirmDialog extends JDialog {

    private final JPasswordField txtPassword = new JPasswordField(22);
    private boolean confirmed = false;

    private PasswordConfirmDialog(Window owner, String actionDescription) {
        super(owner, "Xác thực mật khẩu Quản lý Studio", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(18, 20, 18, 20));
        root.setBackground(Color.WHITE);

        JLabel lblWarn = new JLabel(
            "<html><b>Thao tác yêu cầu xác thực bảo mật:</b><br/>" + actionDescription
            + "<br/><span style='color:#64748b'>Vui lòng nhập lại mật khẩu tài khoản <b>"
            + SessionManager.getCurrentUsername() + "</b> để tiếp tục.</span></html>"
        );
        lblWarn.setFont(UITheme.FONT_REGULAR);
        root.add(lblWarn, BorderLayout.NORTH);

        JPanel form = new JPanel(new BorderLayout(8, 6));
        form.setOpaque(false);
        JLabel lblPass = new JLabel("Mật khẩu xác nhận:");
        lblPass.setFont(UITheme.FONT_BOLD);
        txtPassword.setFont(UITheme.FONT_REGULAR);
        form.add(lblPass, BorderLayout.NORTH);
        form.add(txtPassword, BorderLayout.CENTER);
        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton btnCancel = UITheme.createButton("Hủy", UITheme.MUTED_TEXT);
        JButton btnOk = UITheme.createButton("Xác nhận", UITheme.DANGER);

        btnCancel.addActionListener(e -> dispose());
        btnOk.addActionListener(e -> onConfirm());
        txtPassword.addActionListener(e -> onConfirm());

        actions.add(btnCancel);
        actions.add(btnOk);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setLocationRelativeTo(owner);
    }

    private void onConfirm() {
        String raw = new String(txtPassword.getPassword());
        if (raw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập mật khẩu xác nhận.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!SessionManager.verifyCurrentPassword(raw)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu không chính xác! Thao tác đã bị từ chối.", "Sai mật khẩu", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
            return;
        }
        confirmed = true;
        dispose();
    }

    public static boolean confirm(Component parent, String actionDescription) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        PasswordConfirmDialog dlg = new PasswordConfirmDialog(owner, actionDescription);
        dlg.setVisible(true);
        return dlg.confirmed;
    }
}
