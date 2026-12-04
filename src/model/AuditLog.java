package model;

import java.time.LocalDateTime;

public class AuditLog {
    private int maLog;
    private String tenDangNhap;
    private String hanhDong;
    private String chiTiet;
    private LocalDateTime thoiGian;

    public AuditLog() {
    }

    public AuditLog(int maLog, String tenDangNhap, String hanhDong, String chiTiet, LocalDateTime thoiGian) {
        this.maLog = maLog;
        this.tenDangNhap = tenDangNhap;
        this.hanhDong = hanhDong;
        this.chiTiet = chiTiet;
        this.thoiGian = thoiGian;
    }

    public int getMaLog() { return maLog; }
    public void setMaLog(int maLog) { this.maLog = maLog; }

    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }

    public String getHanhDong() { return hanhDong; }
    public void setHanhDong(String hanhDong) { this.hanhDong = hanhDong; }

    public String getChiTiet() { return chiTiet; }
    public void setChiTiet(String chiTiet) { this.chiTiet = chiTiet; }

    public LocalDateTime getThoiGian() { return thoiGian; }
    public void setThoiGian(LocalDateTime thoiGian) { this.thoiGian = thoiGian; }
}
