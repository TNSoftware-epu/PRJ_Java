package model;

public class NhanVien extends Nguoi {
    private String cccd;
    private String chucVu;
    private int ngayCong;
    private String trangThai;

    public NhanVien() {
    }

    public NhanVien(String maNV, String hoTen, String cccd, String chucVu, String sdt, int ngayCong, String trangThai) {
        super(maNV, hoTen, sdt);
        this.cccd = cccd;
        this.chucVu = chucVu;
        this.ngayCong = ngayCong;
        this.trangThai = trangThai;
    }

    public NhanVien(String maNV, String hoTen, String chucVu, String sdt, int ngayCong, String trangThai) {
        this(maNV, hoTen, "", chucVu, sdt, ngayCong, trangThai);
    }

    public String getMaNV() { return maDinhDanh; }
    public void setMaNV(String maNV) { this.maDinhDanh = maNV; }

    public String getCccd() { return cccd; }
    public void setCccd(String cccd) { this.cccd = cccd; }

    public String getChucVu() { return chucVu; }
    public void setChucVu(String chucVu) { this.chucVu = chucVu; }

    public String getSdt() { return soDienThoai; }
    public void setSdt(String sdt) { this.soDienThoai = sdt; }

    public int getNgayCong() { return ngayCong; }
    public void setNgayCong(int ngayCong) { this.ngayCong = ngayCong; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() {
        return maDinhDanh + " - " + hoTen;
    }
}
