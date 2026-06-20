package motorph;

public class Validator {
    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isNumberOnly(String value) {
        return value != null && value.matches("\\d+");
    }

    public static boolean isDecimalNumber(String value) {
        return value != null && value.matches("\\d+(\\.\\d{1,2})?");
    }

    public static boolean isTextOnly(String value) {
        return value != null && value.matches("[a-zA-ZñÑ .'-]+");
    }

    public static String validateEmployeeInput(String empNo, String firstName, String lastName,
                                               String rate, String hours, String deductions) {
        if (isEmpty(empNo) || isEmpty(firstName) || isEmpty(lastName) ||
            isEmpty(rate) || isEmpty(hours) || isEmpty(deductions)) {
            return "All fields are required. Please complete the form.";
        }

        if (!isNumberOnly(empNo)) {
            return "Employee Number must contain numbers only. Special characters are not allowed.";
        }

        if (!isTextOnly(firstName)) {
            return "First Name must contain letters only. Numbers and special characters are not allowed.";
        }

        if (!isTextOnly(lastName)) {
            return "Last Name must contain letters only. Numbers and special characters are not allowed.";
        }

        if (!isDecimalNumber(rate)) {
            return "Hourly Rate must be a valid number only. Special characters are not allowed.";
        }

        if (!isDecimalNumber(hours)) {
            return "Hours Worked must be a valid number only. Special characters are not allowed.";
        }

        if (!isDecimalNumber(deductions)) {
            return "Deductions must be a valid number only. Special characters are not allowed.";
        }

        double r = Double.parseDouble(rate);
        double h = Double.parseDouble(hours);
        double d = Double.parseDouble(deductions);

        if (r <= 0) return "Hourly Rate must be greater than 0.";
        if (h < 0 || h > 744) return "Hours Worked must be between 0 and 744.";
        if (d < 0) return "Deductions cannot be negative.";

        return null;
    }
}
