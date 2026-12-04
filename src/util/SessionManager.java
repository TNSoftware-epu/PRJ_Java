package util;

import model.TaiKhoan;

/**
 * Quản lý phiên đăng nhập (Session) của người dùng hiện tại trên ứng dụng Desktop.
 */
public final class SessionManager {

    private static TaiKhoan currentUser;

    private SessionManager() {
    }

    public static void login(TaiKhoan user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static TaiKhoan getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static String getCurrentUsername() {
        return currentUser != null ? currentUser.getTenDangNhap() : "system";
    }

    public static String getCurrentRole() {
        return currentUser != null ? currentUser.getVaiTro() : "";
    }

    /**
     * Xác thực lại mật khẩu của người dùng đang đăng nhập (dùng cho nghiệp vụ xóa NV / xóa lịch làm).
     */
    public static boolean verifyCurrentPassword(String rawPassword) {
        if (currentUser == null || rawPassword == null) {
            return false;
        }
        return PasswordUtil.matches(rawPassword, currentUser.getMatKhauHash());
    }
}
