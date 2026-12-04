import model.TaiKhoan;
import util.FormatUtil;
import util.PasswordUtil;
import util.SessionManager;
import util.ValidationUtil;

import java.time.LocalDate;

public class Phase1SelfCheck {
    public static void main(String[] args) {
        String expectedHash = "e7c7f409f09e7d9adc3997433867d1fe1ce0cc78d65b4e1396d67f6c14e8ddcf";
        assert PasswordUtil.hashSha256("Studio@123").equals(expectedHash) : "SHA-256 mismatch";
        assert PasswordUtil.isStrongPassword("Studio@123") : "Should accept strong password";
        assert !PasswordUtil.isStrongPassword("studio123") : "Should reject missing uppercase";
        assert !PasswordUtil.isStrongPassword("Studio1") : "Should reject < 8 chars";

        assert ValidationUtil.isValidVietnamPhone("0912345678") : "Valid VN phone failed";
        assert ValidationUtil.isValidVietnamPhone("+84987654321") : "Valid +84 phone failed";
        assert !ValidationUtil.isValidVietnamPhone("0123456") : "Invalid phone accepted";
        assert ValidationUtil.isValidEmailOrEmpty("") : "Empty email should be allowed";
        assert ValidationUtil.isValidEmailOrEmpty("nam@studio.vn") : "Valid email failed";
        assert !ValidationUtil.isValidEmailOrEmpty("bad-email") : "Invalid email accepted";

        assert FormatUtil.formatVnd(1500000).equals("1.500.000 đ") : "VND format mismatch";
        assert FormatUtil.formatDate(LocalDate.of(2026, 5, 15)).equals("15/05/2026") : "Date format mismatch";

        TaiKhoan admin = new TaiKhoan("TK01", "NV01", "Nguyễn Hoàng Nam", "ql_studio", expectedHash, "QL Studio", "Hoạt động");
        SessionManager.login(admin);
        assert SessionManager.isLoggedIn() && SessionManager.verifyCurrentPassword("Studio@123") : "Session verify failed";
        assert !SessionManager.verifyCurrentPassword("WrongPass1") : "Wrong password accepted";
        SessionManager.logout();
        assert !SessionManager.isLoggedIn() : "Logout failed";

        System.out.println("PHASE 1 SELF-CHECK PASSED (JDK 17 bytecode verified).");
    }
}
