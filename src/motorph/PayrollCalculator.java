package motorph;

public class PayrollCalculator {
    public static double computeGrossPay(double hourlyRate, double hoursWorked) {
        return hourlyRate * hoursWorked;
    }

    public static double computeNetPay(double grossPay, double deductions) {
        return Math.max(grossPay - deductions, 0);
    }
}
