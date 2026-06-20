package motorph;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;

public class BatchReportPanel extends JPanel {

    private final DecimalFormat PESO = new DecimalFormat("₱#,##0.00");

    private final String[] MONTH_NAMES = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    private JTextArea outputArea;
    private JComboBox<String> monthBox;

    public BatchReportPanel() {
        setLayout(new BorderLayout(0, 10));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(BorderFactory.createLineBorder(new Color(169, 218, 230)));

        JLabel monthLabel = new JLabel("Month:");
        monthLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        monthBox = new JComboBox<>();
        for (int i = 0; i < MONTH_NAMES.length; i++) {
            monthBox.addItem((i + 1) + " — " + MONTH_NAMES[i]);
        }
        monthBox.setSelectedIndex(5);

        JButton generateButton = new JButton("Generate All Payslips");
        generateButton.setBackground(new Color(20, 20, 165));
        generateButton.setForeground(Color.WHITE);
        generateButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        generateButton.setFocusPainted(false);
        generateButton.setBorderPainted(false);
        generateButton.setOpaque(true);
        generateButton.setEnabled(true);
        generateButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        controlPanel.add(monthLabel);
        controlPanel.add(monthBox);
        controlPanel.add(generateButton);

        outputArea = new JTextArea();
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        outputArea.setEditable(false);
        outputArea.setBackground(new Color(18, 30, 48));
        outputArea.setForeground(new Color(180, 220, 255));
        outputArea.setBorder(new EmptyBorder(14, 16, 14, 16));

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(169, 218, 230)));

        add(controlPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        generateButton.addActionListener(e -> generateBatchReport());
    }

    private void generateBatchReport() {
        ArrayList<Employee> employees = EmployeeDAO.loadEmployees();

        if (employees.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No employee records found.",
                    "No Records",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int selectedMonth = monthBox.getSelectedIndex();
        String monthName = MONTH_NAMES[selectedMonth];

        StringBuilder sb = new StringBuilder();

        sb.append("╔════════════════════════════════════════════════════════╗\n");
        sb.append("║          MOTORPH — ALL EMPLOYEES PAYROLL REPORT       ║\n");
        sb.append("║          Month: ").append(monthName).append(" 2024\n");
        sb.append("╚════════════════════════════════════════════════════════╝\n\n");

        double totalGross = 0;
        double totalDeductions = 0;
        double totalNet = 0;

        for (Employee emp : employees) {
            emp.computeSalary();

            totalGross += emp.getGrossPay();
            totalDeductions += emp.getDeductions();
            totalNet += emp.getNetPay();

            sb.append("══════════════════════════════════════════════════════════\n");
            sb.append("Employee No. : ").append(emp.getEmployeeNumber()).append("\n");
            sb.append("Name         : ").append(emp.getFirstName()).append(" ").append(emp.getLastName()).append("\n");
            sb.append("Hourly Rate  : ").append(PESO.format(emp.getHourlyRate())).append("\n");
            sb.append("Hours Worked : ").append(emp.getHoursWorked()).append("\n");
            sb.append("Gross Pay    : ").append(PESO.format(emp.getGrossPay())).append("\n");
            sb.append("Deductions   : ").append(PESO.format(emp.getDeductions())).append("\n");
            sb.append("Net Pay      : ").append(PESO.format(emp.getNetPay())).append("\n");
            sb.append("══════════════════════════════════════════════════════════\n\n");
        }

        sb.append("\nSUMMARY TOTALS\n");
        sb.append("──────────────────────────────────────────────────────────\n");
        sb.append("Total Gross Pay  : ").append(PESO.format(totalGross)).append("\n");
        sb.append("Total Deductions : ").append(PESO.format(totalDeductions)).append("\n");
        sb.append("Total Net Pay    : ").append(PESO.format(totalNet)).append("\n");
        sb.append("──────────────────────────────────────────────────────────\n");

        outputArea.setText(sb.toString());
        outputArea.setCaretPosition(0);

        JOptionPane.showMessageDialog(
                this,
                "Batch Payroll Report generated successfully.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}