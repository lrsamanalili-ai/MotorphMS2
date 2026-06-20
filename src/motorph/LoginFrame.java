package motorph;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {

    private static final String VALID_PW = "12345";

    static final Color C_NAVY   = new Color(10, 10, 10);
    static final Color C_RED    = new Color(192, 57, 43);
    static final Color C_AMBER  = new Color(215, 140, 0);
    static final Color C_CARD   = Color.WHITE;
    static final Color C_BORDER = new Color(169, 218, 230);
    static final Color C_TEXT   = new Color(30, 40, 55);
    static final Color C_MUTED  = new Color(100, 115, 135);

    static final Font F_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    static final Font F_BODY  = new Font("Segoe UI", Font.PLAIN, 12);
    static final Font F_SUB   = new Font("Segoe UI", Font.BOLD, 12);
    static final Font F_SMALL = new Font("Segoe UI", Font.PLAIN, 11);

    public LoginFrame() {
        setTitle("MotorPH Payroll System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new GridLayout(1, 2, 0, 0));

        JPanel brand = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setPaint(new GradientPaint(
                        0, 0, C_NAVY,
                        getWidth(), getHeight(),
                        new Color(0, 50, 110)
                ));

                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(255, 255, 255, 12));
                g2.fillOval(-60, -60, 300, 300);

                g2.setColor(new Color(255, 255, 255, 8));
                g2.fillOval(getWidth() - 100, getHeight() - 120, 280, 280);
            }
        };

        GridBagConstraints bc = new GridBagConstraints();
        bc.gridx = 0;
        bc.gridy = GridBagConstraints.RELATIVE;
        bc.fill = GridBagConstraints.HORIZONTAL;
        bc.insets = new Insets(6, 30, 6, 30);

        JLabel gear = new JLabel("\u2699", SwingConstants.CENTER);
        gear.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 56));
        gear.setForeground(C_AMBER);

        JLabel brandName = new JLabel("MotorPH", SwingConstants.CENTER);
        brandName.setFont(new Font("Segoe UI", Font.BOLD, 38));
        brandName.setForeground(Color.WHITE);

        JLabel brandSub = new JLabel("Payroll Management System", SwingConstants.CENTER);
        brandSub.setFont(F_BODY);
        brandSub.setForeground(new Color(160, 185, 220));

        // Professional badges
        JPanel badges = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        badges.setOpaque(false);
        badges.add(roleBadge("Employee"));
        badges.add(roleBadge("Payroll Staff"));

        JLabel note = new JLabel("MS2 Record Management System",
        SwingConstants.CENTER);
        note.setFont(F_SMALL);
        note.setForeground(new Color(120, 155, 200));

        bc.insets = new Insets(2, 30, 2, 30);
        brand.add(gear, bc);
        brand.add(brandName, bc);
        brand.add(brandSub, bc);

        bc.insets = new Insets(14, 30, 6, 30);
        brand.add(badges, bc);

        bc.insets = new Insets(4, 30, 4, 30);
        brand.add(note, bc);

        JPanel formWrap = new JPanel(new GridBagLayout());
        formWrap.setBackground(C_CARD);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(C_CARD);
        form.setBorder(new EmptyBorder(0, 44, 0, 44));
        form.setMaximumSize(new Dimension(380, 500));

        JLabel h1 = new JLabel("Welcome back");
        h1.setFont(F_BODY);
        h1.setForeground(C_MUTED);
        h1.setAlignmentX(0f);

        JLabel h2 = new JLabel("Sign in to your account");
        h2.setFont(F_TITLE);
        h2.setForeground(C_TEXT);
        h2.setAlignmentX(0f);

        JLabel uLbl = fieldLabel("Username");
        JTextField uFld = loginField();

        JLabel pLbl = fieldLabel("Password");
        JPasswordField pFld = new JPasswordField();
        styleLoginField(pFld);

        JLabel errLbl = new JLabel(" ");
        errLbl.setFont(F_SMALL);
        errLbl.setForeground(C_RED);
        errLbl.setAlignmentX(0f);

        JButton loginBtn = primaryBtn("Sign In  \u2192", C_NAVY, 42);
        loginBtn.setAlignmentX(0f);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        form.add(h1);
        form.add(Box.createVerticalStrut(4));
        form.add(h2);
        form.add(Box.createVerticalStrut(28));
        form.add(uLbl);
        form.add(Box.createVerticalStrut(5));
        form.add(uFld);
        form.add(Box.createVerticalStrut(14));
        form.add(pLbl);
        form.add(Box.createVerticalStrut(5));
        form.add(pFld);
        form.add(Box.createVerticalStrut(6));
        form.add(errLbl);
        form.add(Box.createVerticalStrut(18));
        form.add(loginBtn);

        formWrap.add(form);

        ActionListener doLogin = e -> {
            String user = uFld.getText().trim().toLowerCase();
            String pass = new String(pFld.getPassword()).trim();

            if ((!user.equals("employee") && !user.equals("payroll_staff"))
                    || !pass.equals(VALID_PW)) {

                errLbl.setText("\u26A0 Incorrect username or password. Please try again.");
                pFld.setText("");
                shake(this);

            } else {
                dispose();

                // For MS2, both valid accounts open the unified management system
                new PayrollStaffFrame().setVisible(true);
            }
        };

        loginBtn.addActionListener(doLogin);
        pFld.addActionListener(doLogin);
        uFld.addActionListener(e -> pFld.requestFocus());

        root.add(brand);
        root.add(formWrap);
        add(root);

        uFld.requestFocus();
    }

    static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(F_SUB);
        label.setForeground(C_MUTED);
        label.setAlignmentX(0f);
        return label;
    }

    static JTextField loginField() {
        JTextField field = new JTextField();
        field.setFont(F_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER),
                new EmptyBorder(7, 10, 7, 10)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setAlignmentX(0f);
        return field;
    }

    static void styleLoginField(JComponent component) {
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER),
                new EmptyBorder(7, 10, 7, 10)
        ));
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        component.setAlignmentX(0f);
    }

    static JButton primaryBtn(String text, Color bg, int height) {
        JButton button = new JButton(text);
        button.setFont(F_SUB);
        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(0, 16, 0, 16));
        button.setPreferredSize(
                new Dimension(button.getPreferredSize().width + 32, height)
        );

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bg.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bg);
            }
        });

        return button;
    }

    static JLabel roleBadge(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(new Color(220, 235, 255));

        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(80, 120, 180), 1, true),
                new EmptyBorder(6, 14, 6, 14)
        ));

        return label;
    }

    static void shake(JFrame frame) {
        Point original = frame.getLocation();
        int[] offsets = {10, -10, 8, -8, 5, -5, 2, -2, 0};

        Timer timer = new Timer(28, null);
        int[] index = {0};

        timer.addActionListener(e -> {
            if (index[0] < offsets.length) {
                frame.setLocation(original.x + offsets[index[0]], original.y);
                index[0]++;
            } else {
                timer.stop();
                frame.setLocation(original);
            }
        });

        timer.start();
    }
}