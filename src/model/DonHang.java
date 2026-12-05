package model;

import java.time.LocalDateTime;

public class DonHang {
    private String maDH;
    private String maKH;
    private String maPhong;
    private String maGoi;
    private LocalDateTime ngayChup;
    private long tongTien;
    private long tienCoc;
    private TrangThaiDonHang trangThaiEnum = TrangThaiDonHang.CHO_CHUP;

    // Các trường hiển thị mở rộng khi JOIN bảng
    private String tenKhachHang;
    private String tenPhong;
    private String tenGoi;

    public DonHang() {
    }

    public DonHang(String maDH, String maKH, String maPhong, String maGoi,
                   LocalDateTime ngayChup, long tongTien, long tienCoc, String trangThai) {
        this(maDH, maKH, maPhong, maGoi, ngayChup, tongTien, tienCoc, TrangThaiDonHang.fromLabel(trangThai));
    }

    public DonHang(String maDH, String maKH, String maPhong, String maGoi,
                   LocalDateTime ngayChup, long tongTien, long tienCoc, TrangThaiDonHang trangThai) {
        this.maDH = maDH;
        this.maKH = maKH;
        this.maPhong = maPhong;
        this.maGoi = maGoi;
        this.ngayChup = ngayChup;
        this.tongTien = tongTien;
        this.tienCoc = tienCoc;
        this.trangThaiEnum = trangThai != null ? trangThai : TrangThaiDonHang.CHO_CHUP;
    }

    public String getMaDH() { return maDH; }
    public void setMaDH(String maDH) { this.maDH = maDH; }

    public String getMaKH() { return maKH; }
    public void setMaKH(String maKH) { this.maKH = maKH; }

    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }

    public String getMaGoi() { return maGoi; }
    public void setMaGoi(String maGoi) { this.maGoi = maGoi; }

    public LocalDateTime getNgayChup() { return ngayChup; }
    public void setNgayChup(LocalDateTime ngayChup) { this.ngayChup = ngayChup; }

    public long getTongTien() { return tongTien; }
    public void setTongTien(long tongTien) { this.tongTien = tongTien; }

    public long getTienCoc() { return tienCoc; }
    public void setTienCoc(long tienCoc) { this.tienCoc = tienCoc; }

    public String getTrangThai() { return trangThaiEnum.getLabel(); }
    public void setTrangThai(String trangThai) { this.trangThaiEnum = TrangThaiDonHang.fromLabel(trangThai); }

    public TrangThaiDonHang getTrangThaiEnum() { return trangThaiEnum; }
    public void setTrangThaiEnum(TrangThaiDonHang trangThai) {
        this.trangThaiEnum = trangThai != null ? trangThai : TrangThaiDonHang.CHO_CHUP;
    }

    public String getTenKhachHang() { return tenKhachHang; }
    public void setTenKhachHang(String tenKhachHang) { this.tenKhachHang = tenKhachHang; }

    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }

    public String getTenGoi() { return tenGoi; }
    public void setTenGoi(String tenGoi) { this.tenGoi = tenGoi; }

    @Override
    public String toString() {
        return maDH + (tenKhachHang != null ? " - " + tenKhachHang : "");
    }
}
