package motorph;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import javax.swing.table.DefaultTableCellRenderer;

public class EmployeeRecordPanel extends JPanel {

    private ArrayList<Employee> employees;
    private JTable table;
    private DefaultTableModel model;

    private JTextField empNoField;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField rateField;
    private JTextField hoursField;
    private JTextField deductionsField;

    private final DecimalFormat peso = new DecimalFormat("₱#,##0.00");

    public EmployeeRecordPanel() {
        employees = EmployeeDAO.loadEmployees();

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        add(buildFormPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);

        refreshTable();
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Employee Record Management"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        empNoField = new JTextField(10);
        firstNameField = new JTextField(14);
        lastNameField = new JTextField(14);
        rateField = new JTextField(10);
        hoursField = new JTextField(10);
        deductionsField = new JTextField(10);

        styleTextField(empNoField);
        styleTextField(firstNameField);
        styleTextField(lastNameField);
        styleTextField(rateField);
        styleTextField(hoursField);
        styleTextField(deductionsField);

        addField(form, gbc, "Employee Number:", empNoField, 0, 0);
        addField(form, gbc, "First Name:", firstNameField, 2, 0);
        addField(form, gbc, "Last Name:", lastNameField, 4, 0);
        addField(form, gbc, "Hourly Rate:", rateField, 0, 1);
        addField(form, gbc, "Hours Worked:", hoursField, 2, 1);
        addField(form, gbc, "Deductions:", deductionsField, 4, 1);

        JButton addBtn = new JButton("Add Record");
        JButton updateBtn = new JButton("Update Record");
        JButton deleteBtn = new JButton("Delete Record");
        JButton clearBtn = new JButton("Clear");

        styleButton(addBtn, new Color(25, 135, 84));
        styleButton(updateBtn, new Color(20, 20, 165));
        styleButton(deleteBtn, new Color(192, 57, 43));
        styleButton(clearBtn, new Color(108, 117, 125));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        buttons.setBackground(Color.WHITE);
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(clearBtn);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 6;
        form.add(buttons, gbc);

        addBtn.addActionListener(e -> addRecord());
        updateBtn.addActionListener(e -> updateRecord());
        deleteBtn.addActionListener(e -> deleteRecord());
        clearBtn.addActionListener(e -> clearFields());

        return form;
    }

    private JScrollPane buildTablePanel() {
        String[] columns = {
                "Employee Number",
                "Name",
                "Rate",
                "Hours Worked",
                "Deductions",
                "Gross Pay",
                "Net Pay"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(28);
        table.setSelectionBackground(new Color(173, 210, 255));
        table.setSelectionForeground(new Color(30, 40, 55));
        table.setBackground(Color.WHITE);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 225, 235));

JTableHeader header = table.getTableHeader();
header.setPreferredSize(new Dimension(header.getWidth(), 34));

DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
headerRenderer.setBackground(new Color(20, 20, 165));
headerRenderer.setForeground(Color.WHITE);
headerRenderer.setFont(new Font("Segoe UI", Font.BOLD, 13));
headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
    table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
}

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl,
                    Object value,
                    boolean selected,
                    boolean focused,
                    int row,
                    int column
            ) {
                super.getTableCellRendererComponent(tbl, value, selected, focused, row, column);

                setBorder(new EmptyBorder(0, 8, 0, 8));

                if (!selected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(233, 240, 252));
                    setForeground(new Color(30, 40, 55));
                }

                return this;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRecord();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Employee Records"));

        return scrollPane;
    }

    private void addField(JPanel form, GridBagConstraints gbc,
                          String label, JTextField field,
                          int x, int y) {

        gbc.gridx = x;
        gbc.gridy = y;
        gbc.gridwidth = 1;

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(33, 37, 41));

        form.add(lbl, gbc);

        gbc.gridx = x + 1;
        form.add(field, gbc);
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setForeground(new Color(33, 37, 41));
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(169, 218, 230)),
                new EmptyBorder(5, 8, 5, 8)
        ));
    }

    private void styleButton(JButton btn, Color color) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setEnabled(true);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(125, 34));
    }

    private void addRecord() {
        String validation = validateFields();

        if (validation != null) {
            showError(validation);
            return;
        }

        String empNo = empNoField.getText().trim();

        if (EmployeeDAO.findEmployeeIndex(employees, empNo) >= 0) {
            showError("Employee Number already exists. Please use a unique employee number.");
            return;
        }

        Employee emp = buildEmployeeFromFields();
        employees.add(emp);

        EmployeeDAO.saveEmployees(employees);
        refreshTable();
        clearFields();

        JOptionPane.showMessageDialog(
                this,
                "Employee record added and saved to CSV successfully.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void updateRecord() {
        String validation = validateFields();

        if (validation != null) {
            showError(validation);
            return;
        }

        String empNo = empNoField.getText().trim();
        int index = EmployeeDAO.findEmployeeIndex(employees, empNo);

        if (index < 0) {
            showError("Employee Number not found. Select or enter an existing employee record.");
            return;
        }

        employees.set(index, buildEmployeeFromFields());

        EmployeeDAO.saveEmployees(employees);
        refreshTable();
        clearFields();

        JOptionPane.showMessageDialog(
                this,
                "Employee record updated and saved to CSV successfully.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void deleteRecord() {
        String empNo = empNoField.getText().trim();

        if (empNo.isEmpty()) {
            showError("Please enter or select an employee number before deleting.");
            return;
        }

        if (!Validator.isNumberOnly(empNo)) {
            showError("Employee Number must contain numbers only.");
            return;
        }

        int index = EmployeeDAO.findEmployeeIndex(employees, empNo);

        if (index < 0) {
            showError("Employee Number not found.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete Employee #" + empNo + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            employees.remove(index);

            EmployeeDAO.saveEmployees(employees);
            refreshTable();
            clearFields();

            JOptionPane.showMessageDialog(
                    this,
                    "Employee record deleted and CSV file updated.",
                    "Deleted",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private Employee buildEmployeeFromFields() {
        return new Employee(
                empNoField.getText().trim(),
                firstNameField.getText().trim(),
                lastNameField.getText().trim(),
                Double.parseDouble(rateField.getText().trim()),
                Double.parseDouble(hoursField.getText().trim()),
                Double.parseDouble(deductionsField.getText().trim())
        );
    }

    private String validateFields() {
        return Validator.validateEmployeeInput(
                empNoField.getText(),
                firstNameField.getText(),
                lastNameField.getText(),
                rateField.getText(),
                hoursField.getText(),
                deductionsField.getText()
        );
    }

    private void refreshTable() {
        model.setRowCount(0);

        for (Employee emp : employees) {
            emp.computeSalary();

            model.addRow(new Object[]{
                    emp.getEmployeeNumber(),
                    emp.getFirstName() + " " + emp.getLastName(),
                    peso.format(emp.getHourlyRate()),
                    emp.getHoursWorked(),
                    peso.format(emp.getDeductions()),
                    peso.format(emp.getGrossPay()),
                    peso.format(emp.getNetPay())
            });
        }
    }

    private void loadSelectedRecord() {
        int row = table.getSelectedRow();

        if (row < 0) {
            return;
        }

        String empNo = model.getValueAt(row, 0).toString();
        int index = EmployeeDAO.findEmployeeIndex(employees, empNo);

        if (index < 0) {
            return;
        }

        Employee emp = employees.get(index);

        empNoField.setText(emp.getEmployeeNumber());
        firstNameField.setText(emp.getFirstName());
        lastNameField.setText(emp.getLastName());
        rateField.setText(String.valueOf(emp.getHourlyRate()));
        hoursField.setText(String.valueOf(emp.getHoursWorked()));
        deductionsField.setText(String.valueOf(emp.getDeductions()));
    }

    private void clearFields() {
        empNoField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        rateField.setText("");
        hoursField.setText("");
        deductionsField.setText("");

        if (table != null) {
            table.clearSelection();
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Input Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}