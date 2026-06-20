package motorph;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.text.DecimalFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class PayslipPanel extends JPanel {

    private final DecimalFormat PESO = new DecimalFormat("₱#,##0.00");
    private final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("H:mm");

    private final String ATT_CSV = "MotorPH_Employee_Data_-_Attendance_Record.csv";

    private final String[] MONTH_NAMES = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    private final ArrayList<String[]> employees = new ArrayList<>();

    private JTextField employeeField;
    private JComboBox<String> monthBox;
    private JTextArea outputArea;

    public PayslipPanel() {
        loadEmployees();

        setLayout(new BorderLayout(0, 10));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(BorderFactory.createLineBorder(new Color(169, 218, 230)));

        employeeField = new JTextField(10);
        employeeField.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        monthBox = new JComboBox<>();
        for (int i = 0; i < MONTH_NAMES.length; i++) {
            monthBox.addItem((i + 1) + " — " + MONTH_NAMES[i]);
        }
        monthBox.setSelectedIndex(5);

        JButton generateButton = new JButton("Generate Payslip");
        generateButton.setBackground(new Color(20, 20, 165));
        generateButton.setForeground(Color.WHITE);
        generateButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        generateButton.setFocusPainted(false);
        generateButton.setBorderPainted(false);
        generateButton.setOpaque(true);
        generateButton.setEnabled(true);
        generateButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        controlPanel.add(new JLabel("Employee #:"));
        controlPanel.add(employeeField);
        controlPanel.add(new JLabel("Month:"));
        controlPanel.add(monthBox);
        controlPanel.add(generateButton);

        outputArea = new JTextArea();
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        outputArea.setEditable(false);
        outputArea.setBackground(new Color(18, 30, 48));
        outputArea.setForeground(new Color(180, 220, 255));
        outputArea.setCaretColor(Color.WHITE);
        outputArea.setBorder(new EmptyBorder(14, 16, 14, 16));

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(169, 218, 230)));

        add(controlPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        generateButton.addActionListener(e -> generatePayslip());
        employeeField.addActionListener(e -> generatePayslip());
    }

    private void generatePayslip() {
        String empNo = employeeField.getText().trim();

        if (empNo.isEmpty()) {
            showError("Please enter an employee number.");
            return;
        }

        if (!empNo.matches("\\d+")) {
            showError("Employee Number must contain numbers only.");
            return;
        }

        String[] emp = findEmployee(empNo);

        if (emp == null) {
            showError("Employee #" + empNo + " not found.");
            return;
        }

        int month = monthBox.getSelectedIndex() + 1;

        outputArea.setText(buildPayslipText(emp, month));
        outputArea.setCaretPosition(0);
    }

    private String buildPayslipText(String[] emp, int month) {
        double[] hours = computeAttendanceHours(emp[0], month);
        double h1 = hours[0];
        double h2 = hours[1];

        double hourlyRate = amount(emp[10]);
        double basicSalary = amount(emp[9]);
        double riceSubsidy = amount(emp[11]);
        double phoneAllowance = amount(emp[12]);
        double clothingAllowance = amount(emp[13]);

        double gross1 = hourlyRate * h1;
        double gross2 = hourlyRate * h2;
        double monthGross = gross1 + gross2;

        double sss = computeSSS(basicSalary);
        double philHealth = computePhilHealth(basicSalary);
        double pagibig = computePagIbig(basicSalary);
        double taxable = monthGross - sss - philHealth - pagibig;
        double tax = computeTax(taxable);

        double totalDeductions = sss + philHealth + pagibig + tax;
        double allowances = riceSubsidy + phoneAllowance + clothingAllowance;

        double net1 = gross1;
        double net2 = gross2 - totalDeductions + allowances;

        int days = YearMonth.of(2024, month).lengthOfMonth();
        String monthName = MONTH_NAMES[month - 1];

        return String.format(
                "═══════════════════════════════════════════════════════\n" +
                "  %-10s  %-30s  #%s\n" +
                "  Position   : %s\n" +
                "  Status     : %s\n" +
                "  Basic Sal  : %-18s  Hourly: %s\n" +
                "═══════════════════════════════════════════════════════\n" +
                "\n  ┌─── CUTOFF 1: %s 1–15 ─────────────────────────┐\n" +
                "  │  Hours Worked : %6.2f hrs\n" +
                "  │  Gross Pay    : %s\n" +
                "  │  Deductions   : (applied on 2nd cutoff)\n" +
                "  │  Net Pay      : %s\n" +
                "  └────────────────────────────────────────────────┘\n" +
                "\n  ┌─── CUTOFF 2: %s 16–%d ────────────────────────┐\n" +
                "  │  Hours Worked : %6.2f hrs\n" +
                "  │  Gross Pay    : %s\n" +
                "  │  Deductions:\n" +
                "  │    SSS             : %s\n" +
                "  │    PhilHealth      : %s\n" +
                "  │    Pag-IBIG        : %s\n" +
                "  │    Withholding Tax : %s\n" +
                "  │    Total Deductions: %s\n" +
                "  │  Allowances        : %s\n" +
                "  │  Net Pay           : %s\n" +
                "  └────────────────────────────────────────────────┘\n",
                emp[0],
                emp[2] + " " + emp[1],
                emp[0],
                emp[7],
                emp[6],
                PESO.format(basicSalary),
                PESO.format(hourlyRate),
                monthName,
                h1,
                PESO.format(gross1),
                PESO.format(net1),
                monthName,
                days,
                h2,
                PESO.format(gross2),
                PESO.format(sss),
                PESO.format(philHealth),
                PESO.format(pagibig),
                PESO.format(tax),
                PESO.format(totalDeductions),
                PESO.format(allowances),
                PESO.format(net2)
        );
    }

    private double[] computeAttendanceHours(String empId, int month) {
        double h1 = 0;
        double h2 = 0;

        File file = new File(ATT_CSV);

        if (!file.exists()) {
            return new double[]{80.0, 80.0};
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), "ISO-8859-1"))) {

            String line;
            boolean header = true;

            while ((line = br.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }

                if (line.trim().isEmpty()) continue;

                String[] data = parseCSV(line);

                if (data.length < 6) continue;
                if (!data[0].trim().equals(empId)) continue;

                String[] dateParts = data[3].trim().split("/");

                if (dateParts.length < 3) continue;

                int recordMonth = Integer.parseInt(dateParts[0].trim());
                int day = Integer.parseInt(dateParts[1].trim());
                int year = Integer.parseInt(dateParts[2].trim());

                if (year != 2024 || recordMonth != month) continue;

                LocalTime login = LocalTime.parse(data[4].trim(), TIME_FORMAT);
                LocalTime logout = LocalTime.parse(data[5].trim(), TIME_FORMAT);

                double hrs = calculateHours(login, logout);

                if (day <= 15) {
                    h1 += hrs;
                } else {
                    h2 += hrs;
                }
            }

        } catch (Exception ignored) {
        }

        return new double[]{h1, h2};
    }

    private double calculateHours(LocalTime in, LocalTime out) {
        LocalTime grace = LocalTime.of(8, 10);
        LocalTime cut = LocalTime.of(17, 0);
        LocalTime start = LocalTime.of(8, 0);

        if (out.isAfter(cut)) {
            out = cut;
        }

        if (!in.isAfter(grace)) {
            in = start;
        }

        if (out.isBefore(in)) {
            return 0;
        }

        long minutes = Duration.between(in, out).toMinutes();
        minutes = minutes > 60 ? minutes - 60 : 0;

        return Math.min(minutes / 60.0, 8.0);
    }

    private String[] findEmployee(String empNo) {
        for (String[] emp : employees) {
            if (emp[0].equalsIgnoreCase(empNo)) {
                return emp;
            }
        }

        return null;
    }

    private void loadEmployees() {
        File file = new File("MotorPH_Employee_Data_-_Employee_Details.csv");

        if (!file.exists()) {
            loadSampleEmployees();
            return;
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), "ISO-8859-1"))) {

            String line;
            boolean header = true;

            while ((line = br.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }

                if (line.trim().isEmpty()) continue;

                String[] data = parseCSV(line);

                if (data.length >= 19) {
                    employees.add(new String[]{
                            data[0].trim(),
                            data[1].trim(),
                            data[2].trim(),
                            data[3].trim(),
                            data[4].trim(),
                            data[5].trim(),
                            data[10].trim(),
                            data[11].trim(),
                            data[12].trim(),
                            data[13].trim(),
                            data[18].trim(),
                            data[14].trim(),
                            data[15].trim(),
                            data[16].trim()
                    });
                }
            }

        } catch (Exception e) {
            loadSampleEmployees();
        }
    }

    private void loadSampleEmployees() {
        employees.add(new String[]{
                "10001", "Garcia", "Manuel III", "10/11/1983",
                "Makati", "966-860-270", "Regular",
                "Chief Executive Officer", "N/A",
                "90000", "535.71", "1500", "2000", "1000"
        });

        employees.add(new String[]{
                "10002", "Lim", "Antonio", "06/19/1988",
                "Dasmarinas", "171-867-411", "Regular",
                "Chief Operating Officer", "Garcia, Manuel III",
                "60000", "357.14", "1500", "2000", "1000"
        });
    }

    private String[] parseCSV(String line) {
        ArrayList<String> result = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean insideQuotes = false;

        for (char c : line.toCharArray()) {
            if (c == '"') {
                insideQuotes = !insideQuotes;
            } else if (c == ',' && !insideQuotes) {
                result.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }

        result.add(sb.toString());
        return result.toArray(new String[0]);
    }

    private double amount(String value) {
        try {
            return Double.parseDouble(value.replaceAll("[^0-9.]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private double computeSSS(double salary) {
        double[][] sssTable = {
                {0, 3250, 135}, {3250, 3750, 157.5}, {3750, 4250, 180},
                {4250, 4750, 202.5}, {4750, 5250, 225}, {5250, 5750, 247.5},
                {5750, 6250, 270}, {6250, 6750, 292.5}, {6750, 7250, 315},
                {7250, 7750, 337.5}, {7750, 8250, 360}, {8250, 8750, 382.5},
                {8750, 9250, 405}, {9250, 9750, 427.5}, {9750, 10250, 450},
                {10250, 10750, 472.5}, {10750, 11250, 495}, {11250, 11750, 517.5},
                {11750, 12250, 540}, {12250, 12750, 562.5}, {12750, 13250, 585},
                {13250, 13750, 607.5}, {13750, 14250, 630}, {14250, 14750, 652.5},
                {14750, 15250, 675}, {15250, 15750, 697.5}, {15750, 16250, 720},
                {16250, 16750, 742.5}, {16750, 17250, 765}, {17250, 17750, 787.5},
                {17750, 18250, 810}, {18250, 18750, 832.5}, {18750, 19250, 855},
                {19250, 19750, 877.5}, {19750, 20250, 900}, {20250, 20750, 922.5},
                {20750, 21250, 945}, {21250, 21750, 967.5}, {21750, 22250, 990},
                {22250, 22750, 1012.5}, {22750, 23250, 1035}, {23250, 23750, 1057.5},
                {23750, 24250, 1080}, {24250, 24750, 1102.5}, {24750, Double.MAX_VALUE, 1125}
        };

        for (double[] bracket : sssTable) {
            if (salary >= bracket[0] && salary < bracket[1]) {
                return bracket[2];
            }
        }

        return 1125;
    }

    private double computePhilHealth(double salary) {
        if (salary <= 10000) return 300;
        if (salary <= 59999.99) return salary * 0.03 / 2;
        return 900;
    }

    private double computePagIbig(double salary) {
        return Math.min(salary <= 1500 ? salary * 0.01 : salary * 0.02, 100.0);
    }

    private double computeTax(double taxableIncome) {
        if (taxableIncome <= 20833) return 0;
        if (taxableIncome <= 33332) return (taxableIncome - 20833) * 0.20;
        if (taxableIncome <= 66666) return 2500 + (taxableIncome - 33333) * 0.25;
        if (taxableIncome <= 166666) return 10833 + (taxableIncome - 66667) * 0.30;
        if (taxableIncome <= 666666) return 40833.33 + (taxableIncome - 166667) * 0.32;
        return 200833.33 + (taxableIncome - 666667) * 0.35;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }
}
