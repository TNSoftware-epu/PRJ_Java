package model;

public class TaiKhoan {
    private String maTK;
    private String maNV;
    private String hoTenNV; // Trường mở rộng khi JOIN với tbl_NhanVien
    private String tenDangNhap;
    private String matKhauHash;
    private String vaiTro;
    private String trangThai;

    public TaiKhoan() {
    }

    public TaiKhoan(String maTK, String maNV, String hoTenNV, String tenDangNhap,
                    String matKhauHash, String vaiTro, String trangThai) {
        this.maTK = maTK;
        this.maNV = maNV;
        this.hoTenNV = hoTenNV;
        this.tenDangNhap = tenDangNhap;
        this.matKhauHash = matKhauHash;
        this.vaiTro = vaiTro;
        this.trangThai = trangThai;
    }

    public String getMaTK() { return maTK; }
    public void setMaTK(String maTK) { this.maTK = maTK; }

    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }

    public String getHoTenNV() { return hoTenNV; }
    public void setHoTenNV(String hoTenNV) { this.hoTenNV = hoTenNV; }

    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }

    public String getMatKhauHash() { return matKhauHash; }
    public void setMatKhauHash(String matKhauHash) { this.matKhauHash = matKhauHash; }

    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() {
        return tenDangNhap + " (" + vaiTro + ")";
    }
}
