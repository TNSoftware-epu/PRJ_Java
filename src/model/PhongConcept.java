package model;

public class PhongConcept {
    private String maPhong;
    private String tenPhong;
    private long giaTheoGio;
    private String trangThai;

    public PhongConcept() {
    }

    public PhongConcept(String maPhong, String tenPhong, long giaTheoGio, String trangThai) {
        this.maPhong = maPhong;
        this.tenPhong = tenPhong;
        this.giaTheoGio = giaTheoGio;
        this.trangThai = trangThai;
    }

    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }

    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }

    public long getGiaTheoGio() { return giaTheoGio; }
    public void setGiaTheoGio(long giaTheoGio) { this.giaTheoGio = giaTheoGio; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() {
        return maPhong + " - " + tenPhong;
    }
}
