package model;

import java.time.LocalDate;

public class BienBan {
    private String maBienBan;
    private String maNV;
    private String hoTenNV; // Trường mở rộng khi JOIN
    private String noiDungSuVu;
    private long chiPhiBoiThuong;
    private LocalDate ngayLap;

    public BienBan() {
    }

    public BienBan(String maBienBan, String maNV, String hoTenNV,
                   String noiDungSuVu, long chiPhiBoiThuong, LocalDate ngayLap) {
        this.maBienBan = maBienBan;
        this.maNV = maNV;
        this.hoTenNV = hoTenNV;
        this.noiDungSuVu = noiDungSuVu;
        this.chiPhiBoiThuong = chiPhiBoiThuong;
        this.ngayLap = ngayLap;
    }

    public String getMaBienBan() { return maBienBan; }
    public void setMaBienBan(String maBienBan) { this.maBienBan = maBienBan; }

    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }

    public String getHoTenNV() { return hoTenNV; }
    public void setHoTenNV(String hoTenNV) { this.hoTenNV = hoTenNV; }

    public String getNoiDungSuVu() { return noiDungSuVu; }
    public void setNoiDungSuVu(String noiDungSuVu) { this.noiDungSuVu = noiDungSuVu; }

    public long getChiPhiBoiThuong() { return chiPhiBoiThuong; }
    public void setChiPhiBoiThuong(long chiPhiBoiThuong) { this.chiPhiBoiThuong = chiPhiBoiThuong; }

    public LocalDate getNgayLap() { return ngayLap; }
    public void setNgayLap(LocalDate ngayLap) { this.ngayLap = ngayLap; }
}
