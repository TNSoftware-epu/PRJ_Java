package model;

public class NhanVien {
    private String maNV;
    private String hoTen;
    private String chucVu;
    private String sdt;
    private int ngayCong;
    private String trangThai;

    public NhanVien() {
    }

    public NhanVien(String maNV, String hoTen, String chucVu, String sdt, int ngayCong, String trangThai) {
        this.maNV = maNV;
        this.hoTen = hoTen;
        this.chucVu = chucVu;
        this.sdt = sdt;
        this.ngayCong = ngayCong;
        this.trangThai = trangThai;
    }

    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getChucVu() { return chucVu; }
    public void setChucVu(String chucVu) { this.chucVu = chucVu; }

    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }

    public int getNgayCong() { return ngayCong; }
    public void setNgayCong(int ngayCong) { this.ngayCong = ngayCong; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() {
        return maNV + " - " + hoTen;
    }
}
