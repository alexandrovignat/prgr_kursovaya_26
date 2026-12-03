package App;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AuthManager {

    // 1. Хеширование пароля (SHA-256)
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));

            // Переводим байты в строку из 16-ричных символов
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Ошибка хеширования", e);
        }
    }

    // 2. Регистрация (возвращает true, если успешно)
    public static boolean register(String username, String password) {
        String sql = "INSERT INTO users(username, password_hash) VALUES(?, ?)";
        try (Connection conn = DBManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, hashPassword(password)); // Сохраняем только хеш!
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            // Если логин уже существует (UNIQUE), вылетит ошибка
            return false;
        }
    }

    // 3. Вход (возвращает true, если пароль верный)
    public static boolean login(String username, String password) {
        String sql = "SELECT password_hash FROM users WHERE username = ?";
        try (Connection conn = DBManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                String inputHash = hashPassword(password);
                return storedHash.equals(inputHash); // Сравниваем хеши
            }
            return false; // Пользователь не найден
        } catch (SQLException e) {
            System.err.println("ОШИБКА БД ПРИ РЕГИСТРАЦИИ: " + e.getMessage());
            return false;
        }
    }
}