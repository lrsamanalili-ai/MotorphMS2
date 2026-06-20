package motorph;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import javax.swing.table.DefaultTableCellRenderer;

public class EmployeeDirectoryPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;
    private JLabel countLabel;

    private final DecimalFormat PESO = new DecimalFormat("₱#,##0.00");

    public EmployeeDirectoryPanel() {
        setLayout(new BorderLayout(0, 8));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setBackground(new Color(245, 247, 250));

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchField.setText("Search by ID, name, or position...");
        searchField.setForeground(new Color(140, 150, 165));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(169, 218, 230)),
                new EmptyBorder(7, 10, 7, 10)
        ));

        countLabel = new JLabel();
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        countLabel.setForeground(new Color(100, 115, 135));

        topRow.add(searchField, BorderLayout.CENTER);
        topRow.add(countLabel, BorderLayout.EAST);

        add(topRow, BorderLayout.NORTH);

        String[] columns = {
                "#",
                "Employee Number",
                "Full Name",
                "Hourly Rate",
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
        table.setRowHeight(26);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(173, 210, 255));
        table.setSelectionForeground(new Color(30, 40, 55));
        table.setBackground(Color.WHITE);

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

        table.getColumnModel().getColumn(0).setMaxWidth(40);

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

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(169, 218, 230)));
        add(scrollPane, BorderLayout.CENTER);

        JLabel tip = new JLabel("  Tip: Use the search box to find employees by number or name.");
        tip.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tip.setForeground(new Color(150, 165, 185));
        add(tip, BorderLayout.SOUTH);

        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (searchField.getText().equals("Search by ID, name, or position...")) {
                    searchField.setText("");
                    searchField.setForeground(new Color(30, 40, 55));
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (searchField.getText().isBlank()) {
                    searchField.setText("Search by ID, name, or position...");
                    searchField.setForeground(new Color(140, 150, 165));
                }
            }
        });

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void update() {
                String query = searchField.getText();

                if (query.equals("Search by ID, name, or position...")) {
                    query = "";
                }

                loadDirectory(query);
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                update();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                update();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                update();
            }
        });

        loadDirectory("");
    }

    private void loadDirectory(String query) {
        model.setRowCount(0);

        ArrayList<Employee> employees = EmployeeDAO.loadEmployees();
        String search = query == null ? "" : query.toLowerCase().trim();

        int rowNumber = 1;
        int displayed = 0;

        for (Employee emp : employees) {
            emp.computeSalary();

            String fullName = emp.getFirstName() + " " + emp.getLastName();

            String searchableText =
                    emp.getEmployeeNumber() + " " +
                    fullName + " " +
                    emp.getHourlyRate();

            if (!search.isEmpty() && !searchableText.toLowerCase().contains(search)) {
                continue;
            }

            model.addRow(new Object[]{
                    rowNumber++,
                    emp.getEmployeeNumber(),
                    fullName,
                    PESO.format(emp.getHourlyRate()),
                    emp.getHoursWorked(),
                    PESO.format(emp.getDeductions()),
                    PESO.format(emp.getGrossPay()),
                    PESO.format(emp.getNetPay())
            });

            displayed++;
        }

        countLabel.setText("Total: " + displayed + " employee(s)");
    }
}
