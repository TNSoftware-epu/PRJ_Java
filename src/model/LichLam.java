package model;

import java.time.LocalDate;

public class LichLam {
    private String maLich;
    private String maNV;
    private String hoTenNV; // Trường mở rộng khi JOIN
    private String maDH;
    private LocalDate ngayLam;
    private String caLam;
    private String trangThaiDoiCa;

    public LichLam() {
    }

    public LichLam(String maLich, String maNV, String hoTenNV, String maDH,
                   LocalDate ngayLam, String caLam, String trangThaiDoiCa) {
        this.maLich = maLich;
        this.maNV = maNV;
        this.hoTenNV = hoTenNV;
        this.maDH = maDH;
        this.ngayLam = ngayLam;
        this.caLam = caLam;
        this.trangThaiDoiCa = trangThaiDoiCa;
    }

    public String getMaLich() { return maLich; }
    public void setMaLich(String maLich) { this.maLich = maLich; }

    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }

    public String getHoTenNV() { return hoTenNV; }
    public void setHoTenNV(String hoTenNV) { this.hoTenNV = hoTenNV; }

    public String getMaDH() { return maDH; }
    public void setMaDH(String maDH) { this.maDH = maDH; }

    public LocalDate getNgayLam() { return ngayLam; }
    public void setNgayLam(LocalDate ngayLam) { this.ngayLam = ngayLam; }

    public String getCaLam() { return caLam; }
    public void setCaLam(String caLam) { this.caLam = caLam; }

    public String getTrangThaiDoiCa() { return trangThaiDoiCa; }
    public void setTrangThaiDoiCa(String trangThaiDoiCa) { this.trangThaiDoiCa = trangThaiDoiCa; }
}
