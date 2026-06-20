package motorph;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;

public class PayrollStaffFrame extends JFrame {

    static final Color C_NAVY = new Color(10, 10, 10);
    static final Color C_BG = new Color(245, 247, 250);

    public PayrollStaffFrame() {
        setTitle("MotorPH — Payroll Staff Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 780);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(topBar(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(C_BG);

        tabs.addTab("Employee Records", new EmployeeRecordPanel());
        tabs.addTab("Salary Computation", new SalaryPanel());

        // Placeholder MS1-style tabs for consistency
        tabs.addTab("Employee Directory", new EmployeeDirectoryPanel());
        tabs.addTab("View Employee", new EmployeeProfilePanel());
        tabs.addTab("Payroll Calculator", new PayrollCalculatorPanel());
        tabs.addTab("Generate Payslip", new PayslipPanel());
        tabs.addTab("Batch Payroll Report", new BatchReportPanel());

        tabs.addTab("Record Management", new EmployeeRecordPanel());
        tabs.addTab("Salary Computation", new SalaryPanel());

        add(tabs, BorderLayout.CENTER);
        add(statusBar(), BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel topBar() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(C_NAVY);
        header.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel left = new JPanel(new GridLayout(2, 1));
        left.setOpaque(false);

        JLabel title = new JLabel("Payroll Staff Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Manage employees, compute payroll, and update records");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(new Color(160, 185, 220));

        left.add(title);
        left.add(subtitle);

        JButton logout = new JButton("Sign Out");
        logout.setFont(new Font("Segoe UI", Font.BOLD, 11));
        logout.setBackground(new Color(192, 57, 43));
        logout.setForeground(Color.WHITE);
        logout.setFocusPainted(false);
        logout.setBorderPainted(false);

        logout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to sign out?",
                    "Sign Out",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        header.add(left, BorderLayout.WEST);
        header.add(logout, BorderLayout.EAST);

        return header;
    }

    private JPanel statusBar() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(C_NAVY);
        footer.setBorder(new EmptyBorder(5, 14, 5, 14));

        JLabel left = new JLabel("Logged in as: payroll_staff");
        left.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        left.setForeground(new Color(160, 185, 220));

        JLabel right = new JLabel("MotorPH Employee App • Milestone 2");
        right.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        right.setForeground(new Color(100, 130, 170));

        footer.add(left, BorderLayout.WEST);
        footer.add(right, BorderLayout.EAST);
       
        return footer;
    }
}