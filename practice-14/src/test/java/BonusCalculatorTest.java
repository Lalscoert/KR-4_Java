import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class BonusCalculatorTest {

    private final BonusCalculator calculator =
            new BonusCalculator();

    private static final double DELTA = 0.000001;

    @Test
    void kpiBelowThreshold() {
        var employee = new EmployeePerformance(
                100000, 79.99, 4, 2);

        assertEquals(7500,
                calculator.calculate(employee), DELTA);
    }

    @Test
    void kpiExactly80() {
        var employee = new EmployeePerformance(
                100000, 80, 4, 2);

        assertEquals(15000,
                calculator.calculate(employee), DELTA);
    }

    @Test
    void kpiAboveThreshold() {
        var employee = new EmployeePerformance(
                100000, 80.01, 4, 2);

        assertEquals(15000,
                calculator.calculate(employee), DELTA);
    }

    @Test
    void experienceFourYears() {
        var employee = new EmployeePerformance(
                100000, 90, 4, 4);

        assertEquals(15000,
                calculator.calculate(employee), DELTA);
    }

    @Test
    void experienceFiveYears() {
        var employee = new EmployeePerformance(
                100000, 90, 4, 5);

        assertEquals(18000,
                calculator.calculate(employee), DELTA);
    }

    @Test
    void maximumBonus() {
        var employee = new EmployeePerformance(
                100000, 100, 5, 10);

        assertEquals(20000,
                calculator.calculate(employee), DELTA);
    }

    @Test
    void zeroSalary() {
        var employee = new EmployeePerformance(
                0, 90, 4, 5);

        assertEquals(0,
                calculator.calculate(employee), DELTA);
    }

    @Test
    void negativeSalary() {
        var employee = new EmployeePerformance(
                -1000, 90, 4, 2);

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(employee));
    }

    @Test
    void negativeKpi() {
        var employee = new EmployeePerformance(
                100000, -1, 4, 2);

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(employee));
    }

    @Test
    void excessiveKpi() {
        var employee = new EmployeePerformance(
                100000, 100.01, 4, 2);

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(employee));
    }

    @Test
    void negativeExperience() {
        var employee = new EmployeePerformance(
                100000, 90, 4, -1);

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(employee));
    }

    @Test
    void ratingBelowMinimum() {
        var employee = new EmployeePerformance(
                100000, 90, 0, 2);

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(employee));
    }

    @Test
    void ratingAboveMaximum() {
        var employee = new EmployeePerformance(
                100000, 90, 6, 2);

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(employee));
    }

    @Test
    void missingEmployee() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(null));
    }

    @Test
    void invalidSalaryNaN() {
        var employee = new EmployeePerformance(
                Double.NaN, 90, 4, 2);

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(employee));
    }

    @Test
    void infiniteKpi() {
        var employee = new EmployeePerformance(
                100000, Double.POSITIVE_INFINITY, 4, 2);

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(employee));
    }

    // параметризованная проверка рейтинга
    @ParameterizedTest
    @CsvSource({
            "1, 0",
            "2, 0",
            "3, 10000",
            "4, 15000",
            "5, 20000"
    })
    void bonusByRating(int rating, double expected) {

        var employee = new EmployeePerformance(
                100000, 90, rating, 2);

        double actual = calculator.calculate(employee);

        assertEquals(expected, actual, DELTA);
    }
}