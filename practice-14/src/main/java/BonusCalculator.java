public final class BonusCalculator {

    private static final double KPI_THRESHOLD = 80;
    private static final int EXPERIENCE_THRESHOLD = 5;
    private static final double MAX_BONUS_RATE = 0.20;

    public double calculate(EmployeePerformance employee) {

        validate(employee);

        double rate = getBaseRate(employee.getRating());

        double kpiCoefficient =
                employee.getKpiPercent() >= KPI_THRESHOLD
                        ? 1.0 : 0.5;

        double experienceCoefficient =
                employee.getYears() >= EXPERIENCE_THRESHOLD
                        ? 1.2 : 1.0;

        double bonus = employee.getSalary()
                * rate
                * kpiCoefficient
                * experienceCoefficient;

        double maximum =
                employee.getSalary() * MAX_BONUS_RATE;

        return Math.min(bonus, maximum);
    }

    // определение базового процента премии
    private double getBaseRate(int rating) {

        return switch (rating) {
            case 3 -> 0.10;
            case 4 -> 0.15;
            case 5 -> 0.25;
            default -> 0.0;
        };
    }

    // проверка входных данных
    private void validate(EmployeePerformance employee) {

        if (employee == null) {
            throw new IllegalArgumentException(
                    "Данные сотрудника отсутствуют");
        }

        if (!Double.isFinite(employee.getSalary())
                || employee.getSalary() < 0) {

            throw new IllegalArgumentException(
                    "Некорректный оклад");
        }

        if (!Double.isFinite(employee.getKpiPercent())
                || employee.getKpiPercent() < 0
                || employee.getKpiPercent() > 100) {

            throw new IllegalArgumentException(
                    "KPI должен быть от 0 до 100");
        }

        if (employee.getRating() < 1
                || employee.getRating() > 5) {

            throw new IllegalArgumentException(
                    "Рейтинг должен быть от 1 до 5");
        }

        if (employee.getYears() < 0) {
            throw new IllegalArgumentException(
                "Стаж не может быть отрицательным");
        }
    }
}