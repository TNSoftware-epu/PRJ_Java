package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tiện ích băm mật khẩu SHA-256 và kiểm tra độ mạnh mật khẩu.
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    /**
     * Băm mật khẩu dạng chuỗi hex SHA-256 (64 ký tự).
     */
    public static String hashSha256(String plainText) {
        if (plainText == null) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Không hỗ trợ thuật toán SHA-256", ex);
        }
    }

    /**
     * Kiểm tra mật khẩu thô có khớp với giá trị lưu trong DB hay không.
     * Hỗ trợ cả bản băm SHA-256 chuẩn lẫn mật khẩu cũ chưa băm (nếu có).
     */
    public static boolean matches(String plainText, String storedHash) {
        if (plainText == null || storedHash == null) {
            return false;
        }
        return hashSha256(plainText).equalsIgnoreCase(storedHash) || plainText.equals(storedHash);
    }

    /**
     * Độ mạnh mật khẩu: tối thiểu 8 ký tự, gồm ít nhất 1 chữ hoa, 1 chữ thường và 1 chữ số.
     */
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
        }
        return hasUpper && hasLower && hasDigit;
    }

    public static String getStrengthRuleMessage() {
        return "Mật khẩu phải có tối thiểu 8 ký tự, bao gồm ít nhất 1 chữ hoa, 1 chữ thường và 1 chữ số.";
    }
}
