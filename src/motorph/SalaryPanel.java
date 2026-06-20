package motorph;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;

public class SalaryPanel extends JPanel {
    private ArrayList<Employee> employees;
    private JTextField empNoField, nameField, rateField, hoursField, deductionsField, grossField, netField;
    private DecimalFormat peso = new DecimalFormat("₱#,##0.00");

    public SalaryPanel() {
        employees = EmployeeDAO.loadEmployees();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Salary Computation"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        empNoField = new JTextField(15);
        nameField = readonlyField();
        rateField = readonlyField();
        hoursField = readonlyField();
        deductionsField = readonlyField();
        grossField = readonlyField();
        netField = readonlyField();

        JButton searchBtn = new JButton("Search and Compute");
        searchBtn.setBackground(new Color(20, 20, 165));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchBtn.setFocusPainted(false);
        searchBtn.setBorderPainted(false);
        searchBtn.setOpaque(true);
        searchBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addRow(form, gbc, "Employee Number:", empNoField, 0);
        addRow(form, gbc, "Employee Name:", nameField, 1);
        addRow(form, gbc, "Hourly Rate:", rateField, 2);
        addRow(form, gbc, "Hours Worked:", hoursField, 3);
        addRow(form, gbc, "Deductions:", deductionsField, 4);
        addRow(form, gbc, "Gross Pay:", grossField, 5);
        addRow(form, gbc, "Net Pay:", netField, 6);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        form.add(searchBtn, gbc);

        searchBtn.addActionListener(e -> computeSalary());
        empNoField.addActionListener(e -> computeSalary());

        add(form, BorderLayout.NORTH);
    }

    private JTextField readonlyField() {
        JTextField field = new JTextField(15);
        field.setEditable(false);
        field.setBackground(new Color(238, 242, 248));
        return field;
    }

    private void addRow(JPanel form, GridBagConstraints gbc, String label, JTextField field, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        form.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        form.add(field, gbc);
    }

    private void computeSalary() {
        String empNo = empNoField.getText().trim();

        if (!Validator.isNumberOnly(empNo)) {
            JOptionPane.showMessageDialog(this,
                    "Employee Number must contain numbers only.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        employees = EmployeeDAO.loadEmployees();
        int index = EmployeeDAO.findEmployeeIndex(employees, empNo);

        if (index < 0) {
            JOptionPane.showMessageDialog(this,
                    "Employee Number not found.",
                    "Not Found",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Employee emp = employees.get(index);
        emp.computeSalary();

        nameField.setText(emp.getFirstName() + " " + emp.getLastName());
        rateField.setText(peso.format(emp.getHourlyRate()));
        hoursField.setText(String.valueOf(emp.getHoursWorked()));
        deductionsField.setText(peso.format(emp.getDeductions()));
        grossField.setText(peso.format(emp.getGrossPay()));
        netField.setText(peso.format(emp.getNetPay()));

        JOptionPane.showMessageDialog(this,
                "Salary computed successfully.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
