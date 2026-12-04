package dao;

import model.*;
import util.PasswordUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Kho dữ liệu mẫu trên bộ nhớ (In-Memory Mock Data) phục vụ chế độ Demo Fallback
 * khi máy không bật SQL Server hoặc kết nối CSDL thất bại.
 */
public final class DemoDataStore {

    public static final List<NhanVien> NHAN_VIEN = new ArrayList<>();
    public static final List<TaiKhoan> TAI_KHOAN = new ArrayList<>();
    public static final List<BienBan> BIEN_BAN = new ArrayList<>();
    public static final List<KhachHang> KHACH_HANG = new ArrayList<>();
    public static final List<PhongConcept> PHONG_CONCEPT = new ArrayList<>();
    public static final List<GoiChup> GOI_CHUP = new ArrayList<>();
    public static final List<DonHang> DON_HANG = new ArrayList<>();
    public static final List<LichLam> LICH_LAM = new ArrayList<>();
    public static final List<DonNghiPhep> DON_NGHI_PHEP = new ArrayList<>();
    public static final List<AuditLog> AUDIT_LOGS = new ArrayList<>();

    private static final AtomicInteger LOG_SEQ = new AtomicInteger(1);

    static {
        reset();
    }

    private DemoDataStore() {
    }

    public static synchronized void reset() {
        NHAN_VIEN.clear();
        TAI_KHOAN.clear();
        BIEN_BAN.clear();
        KHACH_HANG.clear();
        PHONG_CONCEPT.clear();
        GOI_CHUP.clear();
        DON_HANG.clear();
        LICH_LAM.clear();
        DON_NGHI_PHEP.clear();
        AUDIT_LOGS.clear();
        LOG_SEQ.set(1);

        String defaultHash = PasswordUtil.hashSha256("Studio@123");

        NHAN_VIEN.add(new NhanVien("NV01", "Nguyễn Hoàng Nam", "Quản lý Studio", "0912345678", 26, "Đang làm việc"));
        NHAN_VIEN.add(new NhanVien("NV02", "Trần Minh Anh", "NV tư vấn", "0987654321", 25, "Đang làm việc"));
        NHAN_VIEN.add(new NhanVien("NV03", "Lê Quốc Duy", "Thợ chụp chính", "0934567890", 24, "Đang làm việc"));
        NHAN_VIEN.add(new NhanVien("NV04", "Phạm Khánh Linh", "Kế toán", "0978123456", 26, "Đang làm việc"));
        NHAN_VIEN.add(new NhanVien("NV05", "Hoàng Anh Tuấn", "QL Thiết bị", "0965432198", 22, "Đang làm việc"));

        TAI_KHOAN.add(new TaiKhoan("TK01", "NV01", "Nguyễn Hoàng Nam", "ql_studio", defaultHash, "QL Studio", "Hoạt động"));
        TAI_KHOAN.add(new TaiKhoan("TK02", "NV02", "Trần Minh Anh", "tv_minhanh", defaultHash, "NV tư vấn", "Hoạt động"));
        TAI_KHOAN.add(new TaiKhoan("TK03", "NV03", "Lê Quốc Duy", "photo_duy", defaultHash, "Thợ chụp", "Hoạt động"));
        TAI_KHOAN.add(new TaiKhoan("TK04", "NV04", "Phạm Khánh Linh", "kt_linh", defaultHash, "Kế toán", "Hoạt động"));
        TAI_KHOAN.add(new TaiKhoan("TK05", "NV05", "Hoàng Anh Tuấn", "tb_tuan", defaultHash, "QL Thiết bị", "Bị khóa"));

        BIEN_BAN.add(new BienBan("BB01", "NV03", "Lê Quốc Duy", "Làm vỡ chóa đèn Godox SL60W trong ca chụp chiều", 450000, LocalDate.of(2026, 4, 12)));
        BIEN_BAN.add(new BienBan("BB02", "NV05", "Hoàng Anh Tuấn", "Bàn giao chậm phông nền trắng cho ca sáng", 0, LocalDate.of(2026, 4, 18)));

        KHACH_HANG.add(new KhachHang("KH01", "Phạm Thu Hà", "0901122334", "thuha@gmail.com", "Ba Đình, Hà Nội"));
        KHACH_HANG.add(new KhachHang("KH02", "Đỗ Quang Huy", "0918877665", "quanghuy@gmail.com", "Cầu Giấy, Hà Nội"));
        KHACH_HANG.add(new KhachHang("KH03", "Vũ Ngọc Diệp", "0983456789", "ngocdiep@gmail.com", "Đống Đa, Hà Nội"));
        KHACH_HANG.add(new KhachHang("KH04", "Bùi Minh Chiến", "0945112299", "minhchien@gmail.com", "Thanh Xuân, Hà Nội"));

        PHONG_CONCEPT.add(new PhongConcept("P01", "Phòng Minimalist Trắng", 450000, "Sẵn sàng"));
        PHONG_CONCEPT.add(new PhongConcept("P02", "Phòng Vintage Cổ Điển", 600000, "Sẵn sàng"));
        PHONG_CONCEPT.add(new PhongConcept("P03", "Phòng Hàn Quốc Pastel", 550000, "Sẵn sàng"));

        GOI_CHUP.add(new GoiChup("G01", "Gói Kỷ Yếu Cá Nhân", 1500000, 15, "Đang kinh doanh"));
        GOI_CHUP.add(new GoiChup("G02", "Gói Pre-Wedding Studio", 6500000, 40, "Đang kinh doanh"));
        GOI_CHUP.add(new GoiChup("G03", "Gói Gia Đình Hạnh Phúc", 3200000, 25, "Đang kinh doanh"));
        GOI_CHUP.add(new GoiChup("G04", "Gói Lookbook Thương Hiệu", 4800000, 30, "Đang kinh doanh"));

        DON_HANG.add(new DonHang("DH01", "KH01", "P01", "G01", LocalDateTime.of(2026, 5, 15, 9, 0), 1500000, 500000, "Đã đặt cọc"));
        DON_HANG.add(new DonHang("DH02", "KH02", "P02", "G02", LocalDateTime.of(2026, 5, 16, 14, 0), 6500000, 2000000, "Chờ chụp"));
        DON_HANG.add(new DonHang("DH03", "KH03", "P03", "G03", LocalDateTime.of(2026, 5, 10, 8, 30), 3200000, 3200000, "Đã hoàn tất"));

        LICH_LAM.add(new LichLam("LL01", "NV03", "Lê Quốc Duy", "DH01", LocalDate.of(2026, 5, 15), "Ca sáng (08h-12h)", "Không"));
        LICH_LAM.add(new LichLam("LL02", "NV03", "Lê Quốc Duy", "DH02", LocalDate.of(2026, 5, 16), "Ca chiều (13h-17h)", "Chờ duyệt"));
        LICH_LAM.add(new LichLam("LL03", "NV02", "Trần Minh Anh", "DH01", LocalDate.of(2026, 5, 15), "Ca sáng (08h-12h)", "Không"));

        DON_NGHI_PHEP.add(new DonNghiPhep("NP01", "NV03", "Lê Quốc Duy", LocalDate.of(2026, 5, 20), LocalDate.of(2026, 5, 21), "Việc gia đình tại quê", "Chờ duyệt"));
        DON_NGHI_PHEP.add(new DonNghiPhep("NP02", "NV05", "Hoàng Anh Tuấn", LocalDate.of(2026, 5, 5), LocalDate.of(2026, 5, 5), "Khám sức khỏe định kỳ", "Đã duyệt"));

        AUDIT_LOGS.add(new AuditLog(LOG_SEQ.getAndIncrement(), "ql_studio", "Khởi tạo hệ thống", "Tải dữ liệu mẫu Aura Media Studio (Chế độ Demo)", LocalDateTime.now()));
    }

    public static synchronized int nextLogId() {
        return LOG_SEQ.getAndIncrement();
    }

    public static synchronized String findTenNhanVien(String maNV) {
        return NHAN_VIEN.stream()
            .filter(nv -> nv.getMaNV().equalsIgnoreCase(maNV))
            .map(NhanVien::getHoTen)
            .findFirst().orElse(maNV);
    }

    public static synchronized String findTenKhachHang(String maKH) {
        return KHACH_HANG.stream()
            .filter(kh -> kh.getMaKH().equalsIgnoreCase(maKH))
            .map(KhachHang::getHoTen)
            .findFirst().orElse(maKH);
    }

    public static synchronized String findTenPhong(String maPhong) {
        return PHONG_CONCEPT.stream()
            .filter(p -> p.getMaPhong().equalsIgnoreCase(maPhong))
            .map(PhongConcept::getTenPhong)
            .findFirst().orElse(maPhong);
    }

    public static synchronized String findTenGoi(String maGoi) {
        return GOI_CHUP.stream()
            .filter(g -> g.getMaGoi().equalsIgnoreCase(maGoi))
            .map(GoiChup::getTenGoi)
            .findFirst().orElse(maGoi);
    }
}
