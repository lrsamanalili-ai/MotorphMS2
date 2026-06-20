package motorph;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.text.DecimalFormat;
import java.util.ArrayList;

public class EmployeeProfilePanel extends JPanel {

    private final DecimalFormat PESO = new DecimalFormat("₱#,##0.00");
    private final ArrayList<String[]> employees = new ArrayList<>();

    private JTextField employeeNumberField;
    private JPanel detailHolder;

    public EmployeeProfilePanel() {
        loadEmployees();

        setLayout(new BorderLayout(0, 10));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        topRow.setBackground(Color.WHITE);
        topRow.setBorder(BorderFactory.createLineBorder(new Color(169, 218, 230)));

        JLabel label = new JLabel("Employee Number:");
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));

        employeeNumberField = new JTextField(12);
        employeeNumberField.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JButton viewButton = new JButton("View Details");
        viewButton.setBackground(new Color(20, 20, 165));
        viewButton.setForeground(Color.WHITE);
        viewButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        viewButton.setFocusPainted(false);
        viewButton.setBorderPainted(false);
        viewButton.setOpaque(true);
        viewButton.setEnabled(true);
        viewButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        topRow.add(label);
        topRow.add(employeeNumberField);
        topRow.add(viewButton);

        add(topRow, BorderLayout.NORTH);

        detailHolder = new JPanel(new BorderLayout());
        detailHolder.setBackground(new Color(245, 247, 250));

        JLabel placeholder = new JLabel(
                "Enter an employee number above and click View Details",
                SwingConstants.CENTER
        );
        placeholder.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        placeholder.setForeground(new Color(100, 115, 135));

        detailHolder.add(placeholder, BorderLayout.CENTER);
        add(detailHolder, BorderLayout.CENTER);

        viewButton.addActionListener(e -> viewEmployee());
        employeeNumberField.addActionListener(e -> viewEmployee());
    }

    private void viewEmployee() {
        String empNo = employeeNumberField.getText().trim();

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
            showError("Employee #" + empNo + " was not found.");
            return;
        }

        detailHolder.removeAll();
        detailHolder.add(buildProfileCard(emp), BorderLayout.NORTH);
        detailHolder.revalidate();
        detailHolder.repaint();
    }

    private JPanel buildProfileCard(String[] emp) {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(new Color(245, 247, 250));
        outer.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(169, 218, 230), 1, true),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JLabel title = new JLabel("My Employee Information");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(new Color(20, 20, 165));
        title.setAlignmentX(0f);

        card.add(title);
        card.add(Box.createVerticalStrut(10));
        card.add(new JSeparator());
        card.add(Box.createVerticalStrut(12));

        JPanel grid = new JPanel(new GridLayout(13, 2, 10, 8));
        grid.setBackground(Color.WHITE);

        addProfileRow(grid, "Employee Number:", emp[0]);
        addProfileRow(grid, "Last Name:", emp[1]);
        addProfileRow(grid, "First Name:", emp[2]);
        addProfileRow(grid, "Birthday:", emp[3]);
        addProfileRow(grid, "Position:", emp[7]);
        addProfileRow(grid, "Status:", emp[6]);
        addProfileRow(grid, "Phone:", emp[5]);
        addProfileRow(grid, "Basic Salary:", PESO.format(toAmount(emp[9])));
        addProfileRow(grid, "Hourly Rate:", PESO.format(toAmount(emp[10])));
        addProfileRow(grid, "Rice Subsidy:", PESO.format(toAmount(emp[11])));
        addProfileRow(grid, "Phone Allowance:", PESO.format(toAmount(emp[12])));
        addProfileRow(grid, "Clothing Allowance:", PESO.format(toAmount(emp[13])));
        addProfileRow(grid, "Immediate Supervisor:", emp[8]);

        card.add(grid);
        outer.add(card, BorderLayout.NORTH);

        return outer;
    }

    private void addProfileRow(JPanel grid, String label, String value) {
        JLabel key = new JLabel(label);
        key.setFont(new Font("Segoe UI", Font.BOLD, 12));
        key.setForeground(new Color(100, 115, 135));

        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        val.setForeground(new Color(30, 40, 55));

        grid.add(key);
        grid.add(val);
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

    private double toAmount(String value) {
        try {
            return Double.parseDouble(value.replaceAll("[^0-9.]", ""));
        } catch (Exception e) {
            return 0;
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