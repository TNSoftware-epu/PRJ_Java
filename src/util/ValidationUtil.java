package util;

import java.util.regex.Pattern;

/**
 * Tiện ích kiểm tra hợp lệ dữ liệu đầu vào (CCCD 12 số, SĐT Việt Nam, Email, chuỗi rỗng).
 */
public final class ValidationUtil {

    private static final Pattern CCCD_PATTERN = Pattern.compile("^[0-9]{12}$");

    private static final Pattern VN_PHONE_PATTERN =
        Pattern.compile("^(0|\\+84)(3|5|7|8|9)[0-9]{8}$");

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidationUtil() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidCccd(String cccd) {
        if (isBlank(cccd)) {
            return false;
        }
        return CCCD_PATTERN.matcher(cccd.trim()).matches();
    }

    public static boolean isValidVietnamPhone(String phone) {
        if (isBlank(phone)) {
            return false;
        }
        return VN_PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidEmailOrEmpty(String email) {
        if (isBlank(email)) {
            return true;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }
}
