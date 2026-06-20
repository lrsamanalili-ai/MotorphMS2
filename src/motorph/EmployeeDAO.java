package motorph;

import java.io.*;
import java.util.ArrayList;

public class EmployeeDAO {
    private static final String FILE_NAME = "employees_ms2.csv";

    public static ArrayList<Employee> loadEmployees() {
        ArrayList<Employee> employees = new ArrayList<>();
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            employees.add(new Employee("10001", "Manuel III", "Garcia", 535.71, 160, 1500));
            employees.add(new Employee("10002", "Antonio", "Lim", 357.14, 160, 1200));
            employees.add(new Employee("10003", "Bianca Sofia", "Aquino", 357.14, 160, 1200));
            saveEmployees(employees);
            return employees;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean header = true;

            while ((line = br.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }

                if (line.trim().isEmpty()) continue;

                String[] data = line.split(",");

                if (data.length >= 6) {
                    String empNo = data[0].trim();
                    String firstName = data[1].trim();
                    String lastName = data[2].trim();
                    double rate = Double.parseDouble(data[3].trim());
                    double hours = Double.parseDouble(data[4].trim());
                    double deductions = Double.parseDouble(data[5].trim());

                    employees.add(new Employee(empNo, firstName, lastName, rate, hours, deductions));
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading CSV: " + e.getMessage());
        }

        return employees;
    }

    public static void saveEmployees(ArrayList<Employee> employees) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            pw.println("Employee Number,First Name,Last Name,Hourly Rate,Hours Worked,Deductions,Gross Pay,Net Pay");

            for (Employee emp : employees) {
                emp.computeSalary();
                pw.println(emp.toCSV());
            }
        } catch (IOException e) {
            System.out.println("Error saving CSV: " + e.getMessage());
        }
    }

    public static int findEmployeeIndex(ArrayList<Employee> employees, String employeeNumber) {
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmployeeNumber().equals(employeeNumber)) {
                return i;
            }
        }
        return -1;
    }
}
