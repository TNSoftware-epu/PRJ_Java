package util;

import model.TaiKhoan;

/**
 * Quản lý phiên đăng nhập (Session) và kiểm soát phân quyền RBAC ở tầng nghiệp vụ/DAO.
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
     * Bắt buộc người dùng hiện tại phải thuộc một trong các vai trò được phép.
     */
    public static void requireRole(String... allowedRoles) {
        if (currentUser == null) {
            throw new SecurityException("Bạn chưa đăng nhập hệ thống.");
        }
        String role = currentUser.getVaiTro();
        for (String allowed : allowedRoles) {
            if (allowed.equalsIgnoreCase(role)) {
                return;
            }
        }
        throw new SecurityException("Tài khoản vai trò '" + role + "' không có quyền thực hiện thao tác này.");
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
