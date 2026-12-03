package App;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class FurmaCalculatorTest {

    @Test
    public void testCalculateSopelCount() {
        // Тестируем формулу (1.1) на данных из методички: масса 200 т, интенсивность 3.2
        double mass = 200;
        double intensity = 3.2;
        double theta = 24;

        double[] result = FurmaCalculator.calculate(mass, intensity, theta);

        // Ожидаем, что количество сопел будет 4 (из твоей задачи)
        assertEquals(4.0, result[0], 0.1, "Количество сопел должно быть 4");
    }

    @Test
    public void testCalculateAngle() {
        // Тестируем угол наклона
        double mass = 200;
        double intensity = 3.2;
        double theta = 24;

        double[] result = FurmaCalculator.calculate(mass, intensity, theta);

        // Ожидаем, что угол будет около 11.8 градусов
        assertEquals(11.8, result[1], 0.5, "Угол наклона должен быть около 11.8");
    }
}