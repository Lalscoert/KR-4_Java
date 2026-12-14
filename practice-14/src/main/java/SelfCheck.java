public class SelfCheck {

    public static void main(String[] args) {

        BonusCalculator calculator = new BonusCalculator();

        check("KPI 79.99",
                calculator.calculate(
                        new EmployeePerformance(
                                100000, 79.99, 4, 2)), 7500);

        check("KPI 80",
                calculator.calculate(
                        new EmployeePerformance(
                                100000, 80, 4, 2)), 15000);

        check("Стаж 5 лет",
                calculator.calculate(
                        new EmployeePerformance(
                                100000, 90, 4, 5)), 18000);

        check("Максимальная премия",
                calculator.calculate(
                        new EmployeePerformance(
                                100000, 100, 5, 10)), 20000);

        try {
            calculator.calculate(
                    new EmployeePerformance(
                            100000, 90, 4, -1));

            throw new AssertionError(
                    "Отрицательный стаж не отклонен");

        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] Отрицательный стаж");
        }

        System.out.println("\nУспешных проверок: 5");
        System.out.println("Ошибок: 0");
    }

    private static void check(String name,
                              double actual,
                              double expected) {

        if (Math.abs(actual - expected) < 0.000001) {
            System.out.println("[PASS] " + name);
        } else {
            throw new AssertionError("[FAIL] " + name);
        }
    }
}