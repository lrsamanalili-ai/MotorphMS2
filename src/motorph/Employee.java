package motorph;

public class Employee {
    private String employeeNumber;
    private String firstName;
    private String lastName;
    private double hourlyRate;
    private double hoursWorked;
    private double deductions;
    private double grossPay;
    private double netPay;

    public Employee(String employeeNumber, String firstName, String lastName,
                    double hourlyRate, double hoursWorked, double deductions) {
        this.employeeNumber = employeeNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.hourlyRate = hourlyRate;
        this.hoursWorked = hoursWorked;
        this.deductions = deductions;
        computeSalary();
    }

    public void computeSalary() {
        this.grossPay = PayrollCalculator.computeGrossPay(hourlyRate, hoursWorked);
        this.netPay = PayrollCalculator.computeNetPay(grossPay, deductions);
    }

    public String getEmployeeNumber() { return employeeNumber; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public double getHourlyRate() { return hourlyRate; }
    public double getHoursWorked() { return hoursWorked; }
    public double getDeductions() { return deductions; }
    public double getGrossPay() { return grossPay; }
    public double getNetPay() { return netPay; }

    public void setEmployeeNumber(String employeeNumber) { this.employeeNumber = employeeNumber; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; computeSalary(); }
    public void setHoursWorked(double hoursWorked) { this.hoursWorked = hoursWorked; computeSalary(); }
    public void setDeductions(double deductions) { this.deductions = deductions; computeSalary(); }

    public String toCSV() {
        return employeeNumber + "," + firstName + "," + lastName + "," +
               hourlyRate + "," + hoursWorked + "," + deductions + "," +
               grossPay + "," + netPay;
    }
}


   
