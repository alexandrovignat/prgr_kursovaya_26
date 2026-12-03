package App;

import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        DBManager.initDatabase(); // Инициализация БД

        SwingUtilities.invokeLater(() -> {
            // Запускаем окно логина
            new LoginFrame().setVisible(true);
        });
    }
}