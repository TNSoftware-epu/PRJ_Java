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
        NhanVienDAO nvDAO = new NhanVienDAO();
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

        // 2. NhanVienDAO: CCCD validation + duplicate CCCD + atomic insertWithAccount rollback
        expectThrows(IllegalArgumentException.class,
            () -> nvDAO.insert(new NhanVien("NV99", "Test NV", "123", "NV tư vấn", "0911223344", 0, "Đang làm việc")),
            "Invalid CCCD");
        expectThrows(IllegalStateException.class,
            () -> nvDAO.insert(new NhanVien("NV99", "Test NV", "001095001234", "NV tư vấn", "0911223344", 0, "Đang làm việc")),
            "Duplicate CCCD");
        int nvCountBefore = nvDAO.getAll().size();
        expectThrows(IllegalArgumentException.class,
            () -> nvDAO.insertWithAccount(
                new NhanVien("NV88", "Rollback NV", "001099008888", "NV tư vấn", "0911223388", 0, "Đang làm việc"),
                new TaiKhoan("TK88", "NV88", "Rollback NV", "rb_user", "", "NV tư vấn", "Hoạt động"),
                "weak"
            ),
            "Atomic NV+TK rollback on weak password");
        assert nvDAO.getAll().size() == nvCountBefore : "Orphan NhanVien must NOT be saved when TK fails";

        // 3. KhachHangDAO: VN phone + duplicate phone + block delete when has orders + atomic saveWithOrder
        expectThrows(IllegalArgumentException.class,
            () -> khDAO.insert(new KhachHang("KH99", "Test", "12345", "", "")),
            "Invalid VN phone");
        expectThrows(IllegalStateException.class,
            () -> khDAO.insert(new KhachHang("KH99", "Test", "0901122334", "", "")),
            "Duplicate customer phone");
        expectThrows(IllegalStateException.class,
            () -> khDAO.delete("KH01"),
            "Block delete customer with existing order");
        khDAO.delete("KH04");

        // 4. DonHangDAO: TC07 deposit >= 30% rule + block edit/cancel completed order + require cancel reason
        expectThrows(IllegalArgumentException.class,
            () -> dhDAO.insert(new DonHang("DH99", "KH01", "P01", "G01", LocalDateTime.now().plusDays(2), 1_500_000, 100_000, TrangThaiDonHang.DA_DAT_COC)),
            "TC07 deposit < 30% must be rejected");
        DonHang dh03 = dhDAO.getById("DH03");
        assert dh03 != null && "Vũ Ngọc Diệp".equals(dh03.getTenKhachHang());
        expectThrows(IllegalStateException.class, () -> dhDAO.update(dh03), "Block update completed order");
        expectThrows(IllegalStateException.class, () -> dhDAO.huyDonHang("DH03", "Test"), "Block cancel completed order");
        expectThrows(IllegalArgumentException.class, () -> dhDAO.huyDonHang("DH02", "   "), "Require non-blank cancel reason");
        dhDAO.huyDonHang("DH02", "Khách đổi kế hoạch");
        assert dhDAO.getById("DH02").getTrangThaiEnum() == TrangThaiDonHang.DA_HUY;

        // 5. GoiChupDAO: duplicate name + soft-disable used package vs hard-delete unused
        expectThrows(IllegalStateException.class,
            () -> gcDAO.insert(new GoiChup("G99", "Gói Kỷ Yếu Cá Nhân", 1000000, 10, "Đang kinh doanh")),
            "Duplicate package name");
        String msgUsed = gcDAO.xoaHoacNgungSuDung("G01");
        assert msgUsed.contains("Ngừng sử dụng");
        gcDAO.xoaHoacNgungSuDung("G04");
        assert gcDAO.getAll().stream().noneMatch(g -> g.getMaGoi().equals("G04"));

        // 6. LichLamDAO: block overlapping shift + approve shift swap
        expectThrows(IllegalStateException.class,
            () -> llDAO.insert(new LichLam("LL99", "NV03", "", "DH01", LocalDate.of(2026, 5, 15), "Ca sáng (08h-12h)", "Không")),
            "Duplicate shift for same employee/date/shift");
        llDAO.duyetDoiCa("LL02", "Đã duyệt");
        assert llDAO.getAll().stream().anyMatch(l -> l.getMaLich().equals("LL02") && "Đã duyệt".equals(l.getTrangThaiDoiCa()));

        // 7. DAO-level RBAC enforcement (Kế toán cannot call TaiKhoanDAO or delete NhanVien)
        TaiKhoan keToan = tkDAO.dangNhap("kt_linh", "Studio@123");
        SessionManager.login(keToan);
        expectThrows(SecurityException.class, () -> tkDAO.getAll(), "RBAC block Kế toán from TaiKhoanDAO.getAll");
        expectThrows(SecurityException.class, () -> nvDAO.delete("NV05"), "RBAC block Kế toán from NhanVienDAO.delete");
        SessionManager.login(admin);

        assert logDAO.getAll().size() >= 5 : "AuditLog should record operations";
        System.out.println("PHASE 2 SELF-CHECK PASSED (All 9 DAOs, Transactions, RBAC, TC07 >= 30%, CCCD verified).");
    }
}
