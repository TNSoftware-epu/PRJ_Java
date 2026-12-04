package model;

public class GoiChup {
    private String maGoi;
    private String tenGoi;
    private long giaGoi;
    private int soAnhChinhSua;
    private String trangThai;

    public GoiChup() {
    }

    public GoiChup(String maGoi, String tenGoi, long giaGoi, int soAnhChinhSua, String trangThai) {
        this.maGoi = maGoi;
        this.tenGoi = tenGoi;
        this.giaGoi = giaGoi;
        this.soAnhChinhSua = soAnhChinhSua;
        this.trangThai = trangThai;
    }

    public String getMaGoi() { return maGoi; }
    public void setMaGoi(String maGoi) { this.maGoi = maGoi; }

    public String getTenGoi() { return tenGoi; }
    public void setTenGoi(String tenGoi) { this.tenGoi = tenGoi; }

    public long getGiaGoi() { return giaGoi; }
    public void setGiaGoi(long giaGoi) { this.giaGoi = giaGoi; }

    public int getSoAnhChinhSua() { return soAnhChinhSua; }
    public void setSoAnhChinhSua(int soAnhChinhSua) { this.soAnhChinhSua = soAnhChinhSua; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() {
        return maGoi + " - " + tenGoi;
    }
}
