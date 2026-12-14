public final class EmployeePerformance {

    private final double salary;
    private final double kpiPercent;
    private final int rating;
    private final int years;

    public EmployeePerformance(double salary,
                               double kpiPercent,
                               int rating,
                               int years) {

        this.salary = salary;
        this.kpiPercent = kpiPercent;
        this.rating = rating;
        this.years = years;
    }

    public double getSalary() {
        return salary;
    }

    public double getKpiPercent() {
        return kpiPercent;
    }

    public int getRating() {
        return rating;
    }

    public int getYears() {
        return years;
    }
}