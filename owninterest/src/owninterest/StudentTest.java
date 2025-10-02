package owninterest;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

class Employee {
    private int id;
    private String name;
    private String dept;
    private double salary;

    // Parameterized constructor
    public Employee(int id, String name, String dept, double salary) {
        this.id = id;
        this.name = name;
        this.dept = dept;
        this.salary = salary;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getDept() { return dept; }
    public double getSalary() { return salary; }

    // Setters
    public void setDept(String dept) { this.dept = dept; }
    public void setSalary(double salary) { this.salary = salary; }

    // toString method
    @Override
    public String toString() {
        return "Employee: " + id + " – " + name + " – " + dept + " – " + salary;
    }
}

public class StudentTest {
    public static void main(String[] args) {
        // Store 8 employees
        List<Employee> employees = Arrays.asList(
            new Employee(101, "Rohan", "IT", 55000),
            new Employee(102, "Ravi", "HR", 38000),
            new Employee(103, "Meena", "Finance", 60000),
            new Employee(104, "Arjun", "IT", 45000),
            new Employee(105, "Kiran", "IT", 70000),
            new Employee(106, "Divya", "Finance", 0),    // zero salary
            new Employee(107, "Suresh", "IT", 40000),
            new Employee(108, "Anita", "HR", 80000)
        );

        // 1. Employees from IT dept with salary > 40,000
        System.out.println("IT Department employees with salary > 40,000:");
        employees.stream()
                .filter(e -> e.getDept().equals("IT") && e.getSalary() > 40000)
                .forEach(System.out::println);

        // 2. Top 5 employees with highest salaries
        System.out.println("\nTop 5 Highest Salaries:");
        employees.stream()
                .sorted((e1, e2) -> Double.compare(e2.getSalary(), e1.getSalary()))
                .limit(5)
                .forEach(System.out::println);

        // 3. Display only id and name
        System.out.println("\nEmployee ID and Names:");
        employees.stream()
                .map(e -> e.getId() + " – " + e.getName())
                .forEach(System.out::println);

        // 4. Average salary by department
        System.out.println("\nAverage Salary by Department:");
        Map<String, Double> avgByDept = employees.stream()
                .filter(e -> e.getSalary() > 0)
                .collect(Collectors.groupingBy(Employee::getDept,
                        Collectors.averagingDouble(Employee::getSalary)));
        avgByDept.forEach((dept, avg) -> System.out.println(dept + " -> " + avg));

        // 5. Employee with highest salary
        System.out.println("\nEmployee with Highest Salary:");
        employees.stream()
                .max(Comparator.comparingDouble(Employee::getSalary))
                .ifPresent(System.out::println);

        // 6. Partition: >= 60,000 and < 60,000
        System.out.println("\nPartitioned Employees (>=60000 vs <60000):");
        Map<Boolean, List<Employee>> partitioned = employees.stream()
                .collect(Collectors.partitioningBy(e -> e.getSalary() >= 60000));
        System.out.println(">=60000: " + partitioned.get(true));
        System.out.println("<60000: " + partitioned.get(false));

        // 7. Salary statistics: max, min, average, total
        System.out.println("\nSalary Statistics:");
        DoubleSummaryStatistics stats = employees.stream()
                .filter(e -> e.getSalary() > 0)
                .mapToDouble(Employee::getSalary)
                .summaryStatistics();
        System.out.println("Highest: " + stats.getMax());
        System.out.println("Lowest: " + stats.getMin());
        System.out.println("Average: " + stats.getAverage());
        System.out.println("Total: " + stats.getSum());

        // 8. Ignore salary <= 0 and show count
        long ignored = employees.stream().filter(e -> e.getSalary() <= 0).count();
        System.out.println("\nEmployees ignored (salary <= 0): " + ignored);
    }
}
