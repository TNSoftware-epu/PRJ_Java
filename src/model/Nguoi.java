package model;

/**
 * Lớp trừu tượng cơ sở cho các đối tượng con người trong hệ thống (Nhân viên, Khách hàng).
 */
public abstract class Nguoi {
    protected String maDinhDanh;
    protected String hoTen;
    protected String soDienThoai;

    protected Nguoi() {
    }

    protected Nguoi(String maDinhDanh, String hoTen, String soDienThoai) {
        this.maDinhDanh = maDinhDanh;
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
    }

    public String getMaDinhDanh() { return maDinhDanh; }
    public void setMaDinhDanh(String maDinhDanh) { this.maDinhDanh = maDinhDanh; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public void capNhatThongTin(String hoTen, String soDienThoai) {
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
    }
}
