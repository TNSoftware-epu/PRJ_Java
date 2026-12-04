package model;

import java.time.LocalDate;

public class DonNghiPhep {
    private String maDon;
    private String maNV;
    private String hoTenNV; // Trường mở rộng khi JOIN
    private LocalDate tuNgay;
    private LocalDate denNgay;
    private String lyDo;
    private String trangThai;

    public DonNghiPhep() {
    }

    public DonNghiPhep(String maDon, String maNV, String hoTenNV,
                       LocalDate tuNgay, LocalDate denNgay, String lyDo, String trangThai) {
        this.maDon = maDon;
        this.maNV = maNV;
        this.hoTenNV = hoTenNV;
        this.tuNgay = tuNgay;
        this.denNgay = denNgay;
        this.lyDo = lyDo;
        this.trangThai = trangThai;
    }

    public String getMaDon() { return maDon; }
    public void setMaDon(String maDon) { this.maDon = maDon; }

    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }

    public String getHoTenNV() { return hoTenNV; }
    public void setHoTenNV(String hoTenNV) { this.hoTenNV = hoTenNV; }

    public LocalDate getTuNgay() { return tuNgay; }
    public void setTuNgay(LocalDate tuNgay) { this.tuNgay = tuNgay; }

    public LocalDate getDenNgay() { return denNgay; }
    public void setDenNgay(LocalDate denNgay) { this.denNgay = denNgay; }

    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
}
