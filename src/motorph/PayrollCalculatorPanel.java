package motorph;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.text.DecimalFormat;
import java.util.ArrayList;

public class PayrollCalculatorPanel extends JPanel {

    private final DecimalFormat PESO = new DecimalFormat("₱#,##0.00");
    private final ArrayList<String[]> employees = new ArrayList<>();

    private JTextField empFld, nameFld, posFld, statFld;
    private JTextField startFld, endFld, hoursFld;

    private JLabel basicVal, rateVal, grossVal, sssVal, philVal, pagibigVal;
    private JLabel deductionVal, allowanceVal, netVal;

    private int selectedIndex = -1;

    public PayrollCalculatorPanel() {
        loadEmployees();

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(new Color(245, 247, 250));

        JPanel lookup = card("Employee Lookup");

        empFld = placeholderField("Employee Number (e.g. 10001)");
        JButton searchBtn = button("Search", new Color(10, 10, 10));

        JPanel numRow = new JPanel(new BorderLayout(6, 0));
        numRow.setOpaque(false);
        numRow.add(empFld, BorderLayout.CENTER);
        numRow.add(searchBtn, BorderLayout.EAST);

        nameFld = readonlyField();
        posFld = readonlyField();
        statFld = readonlyField();

        addFormRow(lookup, "Employee Number *", numRow);
        addFormRow(lookup, "Full Name", nameFld);
        addFormRow(lookup, "Position", posFld);
        addFormRow(lookup, "Status", statFld);

        JPanel payCard = card("Pay Coverage & Hours");

        startFld = placeholderField("MM/DD/YYYY");
        endFld = placeholderField("MM/DD/YYYY");

        JPanel dateRow = new JPanel(new GridLayout(1, 2, 6, 0));
        dateRow.setOpaque(false);
        dateRow.add(startFld);
        dateRow.add(endFld);

        hoursFld = placeholderField("e.g. 80");

        addFormRow(payCard, "Pay Coverage Start / End *", dateRow);
        addFormRow(payCard, "Total Hours Worked *", hoursFld);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        btnRow.setOpaque(false);

        JButton clearBtn = button("Clear", new Color(108, 117, 125));
        JButton calcBtn = button("Calculate Payroll", new Color(25, 135, 84));

        btnRow.add(clearBtn);
        btnRow.add(calcBtn);
        payCard.add(btnRow);

        left.add(lookup);
        left.add(Box.createVerticalStrut(10));
        left.add(payCard);

        JPanel right = card("Payroll Summary");

        basicVal = summaryValue();
        rateVal = summaryValue();
        grossVal = summaryValue();
        sssVal = summaryValue();
        philVal = summaryValue();
        pagibigVal = summaryValue();
        deductionVal = summaryValue();
        allowanceVal = summaryValue();
        netVal = summaryValue();

        addSummaryRow(right, "Basic Salary:", basicVal);
        addSummaryRow(right, "Hourly Rate:", rateVal);
        addSummaryRow(right, "Gross Pay:", grossVal);
        addSeparator(right);
        addSummaryRow(right, "SSS Deduction:", sssVal);
        addSummaryRow(right, "PhilHealth:", philVal);
        addSummaryRow(right, "Pag-IBIG:", pagibigVal);
        addSummaryRow(right, "Total Deductions:", deductionVal);
        addSeparator(right);
        addSummaryRow(right, "Total Allowances:", allowanceVal);
        addSummaryRow(right, "NET PAY:", netVal);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setDividerLocation(440);
        split.setDividerSize(5);
        split.setBorder(null);

        add(split, BorderLayout.CENTER);

        searchBtn.addActionListener(e -> searchEmployee());
        empFld.addActionListener(e -> searchEmployee());
        calcBtn.addActionListener(e -> calculatePayroll());
        clearBtn.addActionListener(e -> clearFields());
    }

    private void searchEmployee() {
        String empNo = empFld.getText().trim();

        if (empNo.isEmpty() || empNo.contains("Employee Number")) {
            showError("Please enter an employee number.");
            return;
        }

        if (!empNo.matches("\\d+")) {
            showError("Employee Number must contain numbers only. Special characters are not allowed.");
            return;
        }

        selectedIndex = findEmployeeIndex(empNo);

        if (selectedIndex < 0) {
            showError("Employee #" + empNo + " not found.");
            return;
        }

        String[] emp = employees.get(selectedIndex);

        nameFld.setText(emp[2] + " " + emp[1]);
        posFld.setText(emp[7]);
        statFld.setText(emp[6]);

        JOptionPane.showMessageDialog(
                this,
                "Employee Found!\n\n" +
                        "ID       : " + emp[0] + "\n" +
                        "Name     : " + emp[2] + " " + emp[1] + "\n" +
                        "Position : " + emp[7] + "\n" +
                        "Basic    : " + PESO.format(amount(emp[9])) + "\n" +
                        "Rate     : " + PESO.format(amount(emp[10])),
                "Employee Found",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void calculatePayroll() {
        if (selectedIndex < 0) {
            showError("Please search for an employee first.");
            return;
        }

        String start = startFld.getText().trim();
        String end = endFld.getText().trim();
        String hoursText = hoursFld.getText().trim();

        if (!start.matches("\\d{2}/\\d{2}/\\d{4}")) {
            showError("Pay Coverage Start must be in MM/DD/YYYY format.\nExample: 06/01/2024");
            startFld.requestFocus();
            return;
        }

        if (!end.matches("\\d{2}/\\d{2}/\\d{4}")) {
            showError("Pay Coverage End must be in MM/DD/YYYY format.\nExample: 06/30/2024");
            endFld.requestFocus();
            return;
        }

        if (!hoursText.matches("\\d+(\\.\\d{1,2})?")) {
            showError("Total Hours Worked must contain numbers only. Special characters are not allowed.");
            hoursFld.requestFocus();
            return;
        }

        double hours = Double.parseDouble(hoursText);

        if (hours <= 0 || hours > 744) {
            showError("Total Hours Worked must be between 1 and 744.");
            return;
        }

        String[] emp = employees.get(selectedIndex);

        double basicSalary = amount(emp[9]);
        double hourlyRate = amount(emp[10]);
        double riceSubsidy = amount(emp[11]);
        double phoneAllowance = amount(emp[12]);
        double clothingAllowance = amount(emp[13]);

        double gross = hourlyRate * hours;
        double sss = computeSSS(basicSalary);
        double philHealth = computePhilHealth(basicSalary);
        double pagibig = computePagIbig(basicSalary);
        double taxable = gross - sss - philHealth - pagibig;
        double tax = computeTax(taxable);

        double totalDeductions = sss + philHealth + pagibig + tax;
        double totalAllowances = riceSubsidy + phoneAllowance + clothingAllowance;
        double netPay = Math.max(gross - totalDeductions + totalAllowances, 0);

        basicVal.setText(PESO.format(basicSalary));
        rateVal.setText(PESO.format(hourlyRate));
        grossVal.setText(PESO.format(gross));
        sssVal.setText(PESO.format(sss));
        philVal.setText(PESO.format(philHealth));
        pagibigVal.setText(PESO.format(pagibig));
        deductionVal.setText(PESO.format(totalDeductions));
        allowanceVal.setText(PESO.format(totalAllowances));
        netVal.setText(PESO.format(netPay));

        JOptionPane.showMessageDialog(
                this,
                "Payroll Calculated Successfully!\n\n" +
                        "Employee   : " + emp[2] + " " + emp[1] + "\n" +
                        "Pay Period : " + start + " → " + end + "\n" +
                        "Hours      : " + hours + " hrs\n\n" +
                        "Gross Pay  : " + PESO.format(gross) + "\n" +
                        "SSS        : " + PESO.format(sss) + "\n" +
                        "PhilHealth : " + PESO.format(philHealth) + "\n" +
                        "Pag-IBIG   : " + PESO.format(pagibig) + "\n" +
                        "Tax        : " + PESO.format(tax) + "\n" +
                        "Deductions : " + PESO.format(totalDeductions) + "\n" +
                        "Allowances : " + PESO.format(totalAllowances) + "\n\n" +
                        "NET PAY    : " + PESO.format(netPay),
                "Payroll Summary",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private JPanel card(String title) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(169, 218, 230), 1),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(new Color(20, 20, 165));
        label.setAlignmentX(0f);

        card.add(label);
        card.add(Box.createVerticalStrut(8));
        card.add(new JSeparator());
        card.add(Box.createVerticalStrut(8));

        return card;
    }

    private void addFormRow(JPanel card, String label, JComponent input) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(100, 115, 135));
        lbl.setAlignmentX(0f);

        input.setAlignmentX(0f);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        card.add(lbl);
        card.add(Box.createVerticalStrut(3));
        card.add(input);
        card.add(Box.createVerticalStrut(8));
    }

    private JTextField placeholderField(String placeholder) {
        JTextField field = new JTextField();
        field.setText(placeholder);
        field.setForeground(new Color(140, 150, 165));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(169, 218, 230)),
                new EmptyBorder(5, 8, 5, 8)
        ));

        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(new Color(30, 40, 55));
                }
            }

            public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getText().isBlank()) {
                    field.setText(placeholder);
                    field.setForeground(new Color(140, 150, 165));
                }
            }
        });

        return field;
    }

    private JTextField readonlyField() {
        JTextField field = new JTextField();
        field.setEditable(false);
        field.setBackground(new Color(238, 242, 248));
        field.setForeground(new Color(30, 40, 55));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(169, 218, 230)),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }

    private JButton button(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        return btn;
    }

    private JLabel summaryValue() {
        JLabel label = new JLabel("—");
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(20, 20, 165));
        label.setHorizontalAlignment(SwingConstants.RIGHT);
        return label;
    }

    private void addSummaryRow(JPanel panel, String labelText, JLabel valueLabel) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(new Color(100, 115, 135));

        row.add(label, BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);

        panel.add(row);
        panel.add(Box.createVerticalStrut(4));
    }

    private void addSeparator(JPanel panel) {
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        panel.add(sep);
        panel.add(Box.createVerticalStrut(6));
    }

    private void clearFields() {
        empFld.setText("");
        nameFld.setText("");
        posFld.setText("");
        statFld.setText("");
        startFld.setText("");
        endFld.setText("");
        hoursFld.setText("");

        basicVal.setText("—");
        rateVal.setText("—");
        grossVal.setText("—");
        sssVal.setText("—");
        philVal.setText("—");
        pagibigVal.setText("—");
        deductionVal.setText("—");
        allowanceVal.setText("—");
        netVal.setText("—");

        selectedIndex = -1;
    }

    private int findEmployeeIndex(String empNo) {
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i)[0].equalsIgnoreCase(empNo)) {
                return i;
            }
        }
        return -1;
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
                            data[0].trim(),   // Employee Number
                            data[1].trim(),   // Last Name
                            data[2].trim(),   // First Name
                            data[3].trim(),   // Birthday
                            data[4].trim(),   // Address
                            data[5].trim(),   // Phone
                            data[10].trim(),  // Status
                            data[11].trim(),  // Position
                            data[12].trim(),  // Supervisor
                            data[13].trim(),  // Basic Salary
                            data[18].trim(),  // Hourly Rate
                            data[14].trim(),  // Rice Subsidy
                            data[15].trim(),  // Phone Allowance
                            data[16].trim()   // Clothing Allowance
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
