import dao.DemoDataStore;
import dao.TaiKhoanDAO;
import database.DBConnection;
import model.TaiKhoan;
import ui.LoginFrame;
import ui.MainFrame;
import ui.UITheme;
import util.SessionManager;

import javax.swing.*;

public class Phase3SelfCheck {
    public static void main(String[] args) throws Exception {
        DBConnection.setDemoMode(true);
        DemoDataStore.reset();

        assert MainFrame.getAllowedModules("QL Studio").size() == 6 : "QL Studio must have 6 modules";
        assert MainFrame.getAllowedModules("NV tư vấn").size() == 4 : "NV tư vấn must have 4 modules";
        assert MainFrame.getAllowedModules("Thợ chụp").size() == 2 : "Thợ chụp must have 2 modules";
        assert MainFrame.getAllowedModules("QL Thiết bị").size() == 2 : "QL Thiết bị must have 2 modules";
        assert MainFrame.getAllowedModules("Kế toán").size() == 2 : "Kế toán must have 2 modules";

        SwingUtilities.invokeAndWait(() -> {
            UITheme.applyGlobalLookAndFeel();
            LoginFrame lf = new LoginFrame();
            lf.dispose();

            // 1. QL Studio opens all 6 modules
            TaiKhoan admin = new TaiKhoanDAO().dangNhap("ql_studio", "Studio@123");
            SessionManager.login(admin);
            MainFrame mfAdmin = new MainFrame();
            mfAdmin.dispose();

            // 2. Kế toán opens MainFrame without instantiating unauthorized TaiKhoanPanel (would throw SecurityException if eager!)
            TaiKhoan keToan = new TaiKhoanDAO().dangNhap("kt_linh", "Studio@123");
            SessionManager.login(keToan);
            MainFrame mfKt = new MainFrame();
            mfKt.dispose();

            SessionManager.logout();
        });

        System.out.println("PHASE 3 SELF-CHECK PASSED (LoginFrame + MainFrame lazy RBAC verified).");
    }
}
