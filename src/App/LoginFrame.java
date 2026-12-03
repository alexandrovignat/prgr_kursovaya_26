package App;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    public LoginFrame() {
        setTitle("Авторизация");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(400, 250);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Вход в систему", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField(); // Поле для пароля (скрывает символы)

        JButton loginButton = new JButton("Войти");
        JButton registerButton = new JButton("Регистрация");

        panel.add(title);

        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.add(new JLabel("Логин: "), BorderLayout.WEST);
        userPanel.add(userField, BorderLayout.CENTER);
        panel.add(userPanel);

        JPanel passPanel = new JPanel(new BorderLayout());
        passPanel.add(new JLabel("Пароль: "), BorderLayout.WEST);
        passPanel.add(passField, BorderLayout.CENTER);
        panel.add(passPanel);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        panel.add(buttonPanel);

        // Логика кнопки "Войти"
        loginButton.addActionListener(e -> {
            String login = userField.getText().trim();
            String pass = new String(passField.getPassword()).trim();

            if (AuthManager.login(login, pass)) {
                JOptionPane.showMessageDialog(this, "Успешный вход!");
                this.dispose(); // Закрываем окно логина
                new MainFrame().setVisible(true); // Открываем главное окно
            } else {
                JOptionPane.showMessageDialog(this, "Неверный логин или пароль!",
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Логика кнопки "Регистрация"
        registerButton.addActionListener(e -> {
            String login = userField.getText().trim();
            String pass = new String(passField.getPassword()).trim();

            if (login.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Логин и пароль не должны быть пустыми!");
                return;
            }

            if (AuthManager.register(login, pass)) {
                JOptionPane.showMessageDialog(this, "Регистрация успешна! Теперь войдите.");
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка: такой логин уже существует!",
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });

        add(panel);
    }
}