package App;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class DBManager {

    // Адрес базы данных. localhost - твой ПК, 3306 - порт, coursework - имя базы.
    // Параметры после ? нужны для кодировки и работы без SSL.
    private static final String DB_URL = "jdbc:mysql://localhost:3306/coursework?useSSL=false&serverTimezone=UTC&characterEncoding=utf8";

    // ВПИШИ СЮДА СВОЙ ЛОГИН И ПАРОЛЬ ОТ MYSQL!
    private static final String USER = "root";
    private static final String PASS = "ignat17112011."; // <--- ПАРОЛЬ ОТ MYSQL

    // Метод подключения к БД
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }

    // Метод создания таблиц (вызывается при старте программы)
    public static void initDatabase() {
        String sqlCalculations = "CREATE TABLE IF NOT EXISTS calculations (" +
                "id INT PRIMARY KEY AUTO_INCREMENT," +
                "type VARCHAR(50) NOT NULL," +
                "input_data TEXT NOT NULL," +
                "result_data TEXT NOT NULL," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ");";

        String sqlUsers = "CREATE TABLE IF NOT EXISTS users (" +
                "id INT PRIMARY KEY AUTO_INCREMENT," +
                "username VARCHAR(50) UNIQUE NOT NULL," +
                "password_hash VARCHAR(64) NOT NULL" +
                ");";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sqlCalculations);
            stmt.execute(sqlUsers); // <--- ВОТ ЭТА СТРОКА ДОЛЖНА БЫТЬ
            System.out.println("База данных MySQL успешно инициализирована.");

        } catch (SQLException e) {
            System.err.println("Ошибка при создании таблицы: " + e.getMessage());
        }
    }
    // Метод сохранения расчета в БД
    public static void saveCalculation(String type, String inputs, String results) {
        String sql = "INSERT INTO calculations(type, input_data, result_data) VALUES(?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, type);
            pstmt.setString(2, inputs);
            pstmt.setString(3, results);

            pstmt.executeUpdate(); // Выполняем запрос
            System.out.println("Расчет сохранен в БД MySQL.");

        } catch (SQLException e) {
            System.err.println("Ошибка при сохранении: " + e.getMessage());
        }
    }
    // Метод для получения всех расчетов из БД
    public static java.util.List<Object[]> getAllCalculations() {
        java.util.List<Object[]> list = new java.util.ArrayList<>();
        String sql = "SELECT id, type, input_data, result_data, created_at FROM calculations ORDER BY id DESC";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Object[] row = new Object[5];
                row[0] = rs.getInt("id");
                row[1] = rs.getString("type");
                row[2] = rs.getString("input_data");
                row[3] = rs.getString("result_data");
                row[4] = rs.getString("created_at");
                list.add(row);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при чтении из БД: " + e.getMessage());
        }
        return list;
    }

    // Метод для удаления расчета по ID
    public static void deleteCalculation(int id) {
        String sql = "DELETE FROM calculations WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println("Запись с ID " + id + " удалена.");

        } catch (SQLException e) {
            System.err.println("Ошибка при удалении: " + e.getMessage());
        }
    }
}