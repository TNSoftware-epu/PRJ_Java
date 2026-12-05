package model;

/**
 * Kiểu liệt kê vòng đời trạng thái Đơn hàng dịch vụ.
 */
public enum TrangThaiDonHang {
    CHO_CHUP("Chờ chụp"),
    DA_DAT_COC("Đã đặt cọc"),
    DANG_CHUP("Đang chụp"),
    DA_HOAN_TAT("Đã hoàn tất"),
    DA_HUY("Đã hủy");

    private final String label;

    TrangThaiDonHang(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static TrangThaiDonHang fromLabel(String value) {
        if (value == null || value.isBlank()) {
            return CHO_CHUP;
        }
        String normalized = value.trim();
        for (TrangThaiDonHang tt : values()) {
            if (tt.label.equalsIgnoreCase(normalized) || tt.name().equalsIgnoreCase(normalized)) {
                return tt;
            }
        }
        throw new IllegalArgumentException("Trạng thái đơn hàng không hợp lệ: " + value);
    }

    public static String[] allLabels() {
        TrangThaiDonHang[] vals = values();
        String[] labels = new String[vals.length];
        for (int i = 0; i < vals.length; i++) {
            labels[i] = vals[i].label;
        }
        return labels;
    }

    @Override
    public String toString() {
        return label;
    }
}
