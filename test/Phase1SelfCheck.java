import model.KhachHang;
import model.Nguoi;
import model.NhanVien;
import model.TaiKhoan;
import model.TrangThaiDonHang;
import ui.UITheme;
import util.FormatUtil;
import util.PasswordUtil;
import util.SessionManager;
import util.ValidationUtil;

import java.time.LocalDate;
import java.util.List;

public class Phase1SelfCheck {
    public static void main(String[] args) {
        // 1. PBKDF2WithHmacSHA256 + random salt + anti Pass-the-Hash
        String hash1 = PasswordUtil.hashPassword("Studio@123");
        String hash2 = PasswordUtil.hashPassword("Studio@123");
        assert hash1.startsWith("pbkdf2$65536$") : "PBKDF2 prefix missing";
        assert !hash1.equals(hash2) : "Salted hashes must differ for same password";
        assert PasswordUtil.matches("Studio@123", hash1) : "PBKDF2 verify failed";
        assert PasswordUtil.matches("Studio@123", hash2) : "PBKDF2 verify 2 failed";
        assert !PasswordUtil.matches(hash1, hash1) : "Pass-the-Hash MUST be rejected!";
        assert !PasswordUtil.matches("Studio@123", "Studio@123") : "Plaintext MUST be rejected!";

        assert PasswordUtil.isStrongPassword("Studio@123") : "Should accept strong password";
        assert !PasswordUtil.isStrongPassword("studio123") : "Should reject missing uppercase";
        assert !PasswordUtil.isStrongPassword("Studio1") : "Should reject < 8 chars";

        // 2. ValidationUtil: CCCD 12 digits + VN phone + Email
        assert ValidationUtil.isValidCccd("001095001234") : "Valid CCCD failed";
        assert !ValidationUtil.isValidCccd("001095") : "Short CCCD accepted";
        assert !ValidationUtil.isValidCccd("00109500123A") : "Non-digit CCCD accepted";
        assert ValidationUtil.isValidVietnamPhone("0912345678") : "Valid VN phone failed";
        assert ValidationUtil.isValidVietnamPhone("+84987654321") : "Valid +84 phone failed";
        assert !ValidationUtil.isValidVietnamPhone("0123456") : "Invalid phone accepted";
        assert ValidationUtil.isValidEmailOrEmpty("") : "Empty email should be allowed";
        assert ValidationUtil.isValidEmailOrEmpty("nam@studio.vn") : "Valid email failed";
        assert !ValidationUtil.isValidEmailOrEmpty("bad-email") : "Invalid email accepted";

        // 3. OOP Inheritance (Nguoi) & Enum (TrangThaiDonHang) & MAX-ID code generator
        Nguoi nv = new NhanVien("NV01", "Nguyễn Hoàng Nam", "001095001234", "Quản lý Studio", "0912345678", 26, "Đang làm việc");
        Nguoi kh = new KhachHang("KH01", "Phạm Thu Hà", "0901122334", "thuha@gmail.com", "Hà Nội");
        assert nv.getMaDinhDanh().equals("NV01") && kh.getMaDinhDanh().equals("KH01") : "Nguoi inheritance failed";
        assert TrangThaiDonHang.fromLabel("Đã đặt cọc") == TrangThaiDonHang.DA_DAT_COC : "Enum lookup failed";
        assert UITheme.nextCode("DH", List.of("DH01", "DH09", "DH10")).equals("DH11") : "nextCode MAX-ID failed";

        assert FormatUtil.formatVnd(1500000).equals("1.500.000 đ") : "VND format mismatch";
        assert FormatUtil.formatDate(LocalDate.of(2026, 5, 15)).equals("15/05/2026") : "Date format mismatch";

        TaiKhoan admin = new TaiKhoan("TK01", "NV01", "Nguyễn Hoàng Nam", "ql_studio", hash1, "QL Studio", "Hoạt động");
        SessionManager.login(admin);
        assert SessionManager.isLoggedIn() && SessionManager.verifyCurrentPassword("Studio@123") : "Session verify failed";
        assert !SessionManager.verifyCurrentPassword("WrongPass1") : "Wrong password accepted";
        SessionManager.logout();
        assert !SessionManager.isLoggedIn() : "Logout failed";

        System.out.println("PHASE 1 SELF-CHECK PASSED (PBKDF2+salt, Nguoi, TrangThaiDonHang, CCCD, MAX-ID verified).");
    }
}
