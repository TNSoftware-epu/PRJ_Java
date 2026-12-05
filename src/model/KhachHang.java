package model;

public class KhachHang extends Nguoi {
    private String email;
    private String diaChi;

    public KhachHang() {
    }

    public KhachHang(String maKH, String hoTen, String sdt, String email, String diaChi) {
        super(maKH, hoTen, sdt);
        this.email = email;
        this.diaChi = diaChi;
    }

    public String getMaKH() { return maDinhDanh; }
    public void setMaKH(String maKH) { this.maDinhDanh = maKH; }

    public String getSdt() { return soDienThoai; }
    public void setSdt(String sdt) { this.soDienThoai = sdt; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    @Override
    public String toString() {
        return maDinhDanh + " - " + hoTen + " (" + soDienThoai + ")";
    }
}
