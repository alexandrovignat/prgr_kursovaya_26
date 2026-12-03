package App;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private JTextField fieldMass;
    private JTextField fieldIntensity;
    private JTextField fieldTheta;
    private JTextField fieldPressure;
    private JTextField fieldTemp;
    private JLabel resultLabel;
    private JComboBox<String> typeCombo;
    public MainFrame() {
        setTitle("Расчёт кислородной фурмы и сопла Лаваля");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setJMenuBar(createMenuBar());
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Расчёты", createCalculationPanel());
        tabs.add("History", new HistoryPanel());
        //tabs.add("Help", new JPanel());
        add(tabs, BorderLayout.CENTER);
    }
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        JMenuItem logoutItem = new JMenuItem("Выйти из аккаунта");
        logoutItem.addActionListener(e -> {
            this.dispose(); // Закрываем текущее окно
            new LoginFrame().setVisible(true); // Открываем окно логина
        });
        fileMenu.add(logoutItem);
        fileMenu.addSeparator(); // Рисует линию-разделитель
        fileMenu.add(exitItem);
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About programm");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Курсовая работа, Вариант 1, Александров И.С.:\n Расчет фурмы и сопла Лаваля",
                "About programm",
                JOptionPane.INFORMATION_MESSAGE
        ));
        helpMenu.add(aboutItem);
        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }
    private JPanel createCalculationPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Calculation Type:"));
        typeCombo = new JComboBox<>(new String[]{
                "Кислородная фурма",
                "Сопло Лаваля"
        });
        topPanel.add(typeCombo);
        panel.add(topPanel, BorderLayout.NORTH);
        JPanel formPanel = new JPanel(new GridLayout(0,2,10,10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Input parametres"));

        fieldMass = new JTextField("200");
        fieldIntensity = new JTextField("3.2");
        fieldTheta = new JTextField("24");
        fieldPressure = new JTextField("16");
        fieldTemp = new JTextField("293");

        formPanel.add(new JLabel("Масса плавки (М), т:"));
        formPanel.add(fieldMass);

        formPanel.add(new JLabel("Интенсивность (q), м³/т·мин:"));
        formPanel.add(fieldIntensity);

        formPanel.add(new JLabel("Угол раскрытия (θ), град:"));
        formPanel.add(fieldTheta);

        formPanel.add(new JLabel("Давление (P), ата:"));
        formPanel.add(fieldPressure);

        formPanel.add(new JLabel("Температура (T), К:"));
        formPanel.add(fieldTemp);

        panel.add(formPanel, BorderLayout.CENTER);
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton calcButton = new JButton("Calculate");
        resultLabel = new JLabel("Result: ---");
        bottomPanel.add(calcButton);
        bottomPanel.add(resultLabel);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        calcButton.addActionListener(e -> {
            try {//VVOD DANNIH
                double mass = Double.parseDouble(fieldMass.getText().trim());
                double intensity = Double.parseDouble(fieldIntensity.getText().trim());
                double theta = Double.parseDouble(fieldTheta.getText().trim());
                double pressure = Double.parseDouble(fieldPressure.getText().trim());
                double temp = Double.parseDouble(fieldTemp.getText().trim());
                String inputString = String.format("Масса: %.1f; Инт: %.1f; Угол: %.1f; Давл: %.1f; Темп: %.1f",
                        mass, intensity, theta, pressure, temp);
                String selectedType = (String) typeCombo.getSelectedItem();
                String resultHtml = "<html>";
                if (selectedType.equals("Кислородная фурма")) {
                    double[] res = FurmaCalculator.calculate(mass, intensity, theta);
                    resultHtml += "Число сопел " + (int)res[0] + "<br>";
                    resultHtml += "Угол наклона: " + String.format("%.1f", res[1]) + "°";
                    DBManager.saveCalculation("Фурма", inputString, resultHtml);

                } else {
                    double res[] = LavalCalculator.calculate(mass, intensity, pressure, temp);
                    resultHtml += "d<sub>крит</sub> = " + String.format("%.1f", res[0]) + " мм<br>";
                    resultHtml += "d<sub>вых</sub> = " + String.format("%.1f", res[1]) + " мм<br>";
                    resultHtml += "Скорость = " + String.format("%.1f", res[2]) + " м/c<br>";
                    resultHtml += "Длина = " + String.format("%.1f", res[3]) + " мм";
                    DBManager.saveCalculation("Лаваль", inputString, resultHtml);
                }
                resultHtml += "</html>";
                resultLabel.setText(resultHtml);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка! Вводите только числа (дробная часть через точку, например 3.2)",
                        "Ошибка ввода",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        return panel;

    }
}
