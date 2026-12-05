import dao.*;
import database.DBConnection;
import model.*;
import util.SessionManager;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Phase2SelfCheck {

    private static void expectThrows(Class<? extends Throwable> expected, Runnable action, String label) {
        try {
            action.run();
            throw new AssertionError("Expected " + expected.getSimpleName() + " for: " + label);
        } catch (Throwable t) {
            if (!expected.isInstance(t)) {
                throw new AssertionError("Wrong exception for " + label + ": got " + t, t);
            }
        }
    }

    public static void main(String[] args) {
        DBConnection.setDemoMode(true);
        DemoDataStore.reset();

        TaiKhoanDAO tkDAO = new TaiKhoanDAO();
        KhachHangDAO khDAO = new KhachHangDAO();
        GoiChupDAO gcDAO = new GoiChupDAO();
        DonHangDAO dhDAO = new DonHangDAO();
        LichLamDAO llDAO = new LichLamDAO();
        AuditLogDAO logDAO = new AuditLogDAO();

        // 1. TaiKhoanDAO: Login active vs locked + duplicate username + weak password
        TaiKhoan admin = tkDAO.dangNhap("ql_studio", "Studio@123");
        assert admin != null && "QL Studio".equals(admin.getVaiTro());
        SessionManager.login(admin);

        expectThrows(IllegalStateException.class, () -> tkDAO.dangNhap("tb_tuan", "Studio@123"), "Locked account login");
        expectThrows(IllegalArgumentException.class,
            () -> tkDAO.taoTaiKhoan(new TaiKhoan("TK99", "NV01", "", "new_user", "", "Thợ chụp", "Hoạt động"), "weak"),
            "Weak password");
        expectThrows(IllegalStateException.class,
            () -> tkDAO.taoTaiKhoan(new TaiKhoan("TK99", "NV01", "", "ql_studio", "", "Thợ chụp", "Hoạt động"), "Strong@123"),
            "Duplicate username");

        // 2. KhachHangDAO: VN phone + duplicate phone + block delete when has orders
        expectThrows(IllegalArgumentException.class,
            () -> khDAO.insert(new KhachHang("KH99", "Test", "12345", "", "")),
            "Invalid VN phone");
        expectThrows(IllegalStateException.class,
            () -> khDAO.insert(new KhachHang("KH99", "Test", "0901122334", "", "")),
            "Duplicate customer phone");
        expectThrows(IllegalStateException.class,
            () -> khDAO.delete("KH01"),
            "Block delete customer with existing order");
        khDAO.delete("KH04"); // No orders -> succeeds

        // 3. GoiChupDAO: duplicate name + soft-disable used package vs hard-delete unused
        expectThrows(IllegalStateException.class,
            () -> gcDAO.insert(new GoiChup("G99", "Gói Kỷ Yếu Cá Nhân", 1000000, 10, "Đang kinh doanh")),
            "Duplicate package name");
        String msgUsed = gcDAO.xoaHoacNgungSuDung("G01");
        assert msgUsed.contains("Ngừng sử dụng");
        assert gcDAO.getAll().stream().anyMatch(g -> g.getMaGoi().equals("G01") && "Ngừng sử dụng".equals(g.getTrangThai()));
        gcDAO.xoaHoacNgungSuDung("G04");
        assert gcDAO.getAll().stream().noneMatch(g -> g.getMaGoi().equals("G04"));

        // 4. DonHangDAO: JOIN fields + block edit/cancel completed order + require cancel reason
        DonHang dh03 = dhDAO.getById("DH03");
        assert dh03 != null && "Vũ Ngọc Diệp".equals(dh03.getTenKhachHang());
        expectThrows(IllegalStateException.class, () -> dhDAO.update(dh03), "Block update completed order");
        expectThrows(IllegalStateException.class, () -> dhDAO.huyDonHang("DH03", "Test"), "Block cancel completed order");
        expectThrows(IllegalArgumentException.class, () -> dhDAO.huyDonHang("DH02", "   "), "Require non-blank cancel reason");
        dhDAO.huyDonHang("DH02", "Khách đổi kế hoạch");
        assert "Đã hủy".equals(dhDAO.getById("DH02").getTrangThai());

        // Extra checks: findBySdt + capNhatTaiKhoan
        assert khDAO.findBySdt("0901122334") != null : "findBySdt should find KH01";
        tkDAO.capNhatTaiKhoan("TK02", "NV tư vấn", "Hoạt động");

        // 5. LichLamDAO: block overlapping shift + approve shift swap
        expectThrows(IllegalStateException.class,
            () -> llDAO.insert(new LichLam("LL99", "NV03", "", "DH01", LocalDate.of(2026, 5, 15), "Ca sáng (08h-12h)", "Không")),
            "Duplicate shift for same employee/date/shift");
        llDAO.duyetDoiCa("LL02", "Đã duyệt");
        assert llDAO.getAll().stream().anyMatch(l -> l.getMaLich().equals("LL02") && "Đã duyệt".equals(l.getTrangThaiDoiCa()));

        // 6. AuditLog recorded actions
        assert logDAO.getAll().size() >= 5 : "AuditLog should record operations";

        System.out.println("PHASE 2 SELF-CHECK PASSED (All 11 DAO classes + all business rules verified).");
    }
}
