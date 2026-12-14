import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            BonusCalculator calculator = new BonusCalculator();

            System.out.println("=== КАЛЬКУЛЯТОР ПРЕМИИ ===");

            System.out.print("Оклад сотрудника: ");
            double salary = Double.parseDouble(
                    scanner.nextLine().trim().replace(',', '.'));

            System.out.print("Выполнение KPI (%): ");
            double kpi = Double.parseDouble(
                    scanner.nextLine().trim().replace(',', '.'));

            System.out.print("Рейтинг (1-5): ");
            int rating = Integer.parseInt(
                    scanner.nextLine().trim());

            System.out.print("Стаж (лет): ");
            int years = Integer.parseInt(
                    scanner.nextLine().trim());

            EmployeePerformance employee =
                    new EmployeePerformance(
                            salary, kpi, rating, years);

            double bonus = calculator.calculate(employee);

            System.out.println("\n=== РЕЗУЛЬТАТ ===");

            System.out.printf("Оклад: %.2f руб.%n", salary);
            System.out.printf("Премия: %.2f руб.%n", bonus);
            System.out.printf("Итого: %.2f руб.%n", salary + bonus);

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: необходимо вводить числа");

        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());

        } catch (java.util.NoSuchElementException e) {
            System.out.println("Ошибка: отсутствуют входные данные");
        }
    }
}