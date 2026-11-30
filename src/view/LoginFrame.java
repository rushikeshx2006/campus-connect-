package view;

import connection.DBConnection;
import dao.UserDAO;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * LoginFrame - Authentication screen for CampusConnect.
 * Features a modern blue-themed branding panel, input validation,
 * database connectivity checker, and quick demo credentials.
 */
public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnRegister;
    private JButton btnTestDB;
    private JLabel lblStatus;

    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        setTitle("CampusConnect – Login");
        setSize(780, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
    }

    private void initComponents() {
        // Main split container
        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        // ==========================================
        // LEFT PANEL: Brand & Welcome Banner (Navy Blue)
        // ==========================================
        JPanel brandPanel = new JPanel();
        brandPanel.setBackground(UITheme.PRIMARY_NAVY);
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setBorder(new EmptyBorder(50, 40, 50, 40));

        JLabel lblLogo = new JLabel("🎓");
        lblLogo.setFont(new Font("Segoe UI", Font.PLAIN, 56));
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblBrandTitle = new JLabel("CampusConnect");
        lblBrandTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblBrandTitle.setForeground(Color.WHITE);
        lblBrandTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblBrandSub = new JLabel("Smart Lost & Found System");
        lblBrandSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblBrandSub.setForeground(new Color(191, 219, 254)); // Soft light blue
        lblBrandSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblDesc = new JLabel("<html><div style='text-align: center; color: #E2E8F0; font-size: 11px;'>"
                + "<br><br>Empowering campus communities to easily report, track, and recover lost and found belongings."
                + "<br><br><b>Key Features:</b><br>"
                + "• Instant Lost & Found Reporting<br>"
                + "• Live Search & Categorized Filters<br>"
                + "• Real-Time Dashboard Statistics<br>"
                + "• Secure Student Authentication</div></html>");
        lblDesc.setAlignmentX(Component.CENTER_ALIGNMENT);

        brandPanel.add(Box.createVerticalGlue());
        brandPanel.add(lblLogo);
        brandPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        brandPanel.add(lblBrandTitle);
        brandPanel.add(lblBrandSub);
        brandPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        brandPanel.add(lblDesc);
        brandPanel.add(Box.createVerticalGlue());

        // ==========================================
        // RIGHT PANEL: Login Form (White Background)
        // ==========================================
        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(new EmptyBorder(45, 40, 35, 40));

        JLabel lblSignIn = new JLabel("Sign In");
        lblSignIn.setFont(UITheme.FONT_TITLE);
        lblSignIn.setForeground(UITheme.TEXT_DARK);
        lblSignIn.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSignInSub = new JLabel("Enter your credentials to access the system");
        lblSignInSub.setFont(UITheme.FONT_SMALL);
        lblSignInSub.setForeground(UITheme.TEXT_MUTED);
        lblSignInSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Username Field
        JLabel lblUser = UITheme.createFormLabel("Username");
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtUsername = UITheme.createTextField(20);
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Password Field
        JLabel lblPass = UITheme.createFormLabel("Password");
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPassword = UITheme.createPasswordField(20);
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Enter key triggers login
        KeyAdapter enterKeyAdapter = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleLogin();
                }
            }
        };
        txtUsername.addKeyListener(enterKeyAdapter);
        txtPassword.addKeyListener(enterKeyAdapter);

        // Action Buttons
        btnLogin = UITheme.createPrimaryButton("Login to Account");
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> handleLogin());

        btnRegister = UITheme.createSecondaryButton("Register New Account");
        btnRegister.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnRegister.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRegister.addActionListener(e -> openRegisterScreen());

        // Quick demo fills
        JPanel demoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        demoPanel.setOpaque(false);
        demoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDemo = new JLabel("Demo fill:");
        lblDemo.setFont(UITheme.FONT_SMALL);
        lblDemo.setForeground(UITheme.TEXT_MUTED);

        JButton btnFillAdmin = new JButton("Admin");
        styleMiniLinkButton(btnFillAdmin);
        btnFillAdmin.addActionListener(e -> {
            txtUsername.setText("admin");
            txtPassword.setText("admin123");
        });

        JButton btnFillStudent = new JButton("Student (Rahul)");
        styleMiniLinkButton(btnFillStudent);
        btnFillStudent.addActionListener(e -> {
            txtUsername.setText("rahul");
            txtPassword.setText("rahul123");
        });

        demoPanel.add(lblDemo);
        demoPanel.add(btnFillAdmin);
        demoPanel.add(new JLabel("|"));
        demoPanel.add(btnFillStudent);

        // Database test button and status
        JPanel dbPanel = new JPanel(new BorderLayout(5, 0));
        dbPanel.setOpaque(false);
        dbPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        dbPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnTestDB = new JButton("⚡ Check Database");
        styleMiniLinkButton(btnTestDB);
        btnTestDB.addActionListener(e -> checkDatabaseConnection());

        lblStatus = new JLabel("DB: Ready");
        lblStatus.setFont(UITheme.FONT_SMALL);
        lblStatus.setForeground(UITheme.TEXT_MUTED);

        dbPanel.add(btnTestDB, BorderLayout.WEST);
        dbPanel.add(lblStatus, BorderLayout.EAST);

        // Assemble Form
        formPanel.add(lblSignIn);
        formPanel.add(lblSignInSub);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        formPanel.add(lblUser);
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        formPanel.add(txtUsername);
        formPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        formPanel.add(lblPass);
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        formPanel.add(txtPassword);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        formPanel.add(demoPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 16)));

        formPanel.add(btnLogin);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(btnRegister);
        formPanel.add(Box.createVerticalGlue());
        formPanel.add(dbPanel);

        // Add panels to frame
        mainPanel.add(brandPanel);
        mainPanel.add(formPanel);
        add(mainPanel);
    }

    private void styleMiniLinkButton(JButton btn) {
        btn.setFont(UITheme.FONT_SMALL);
        btn.setForeground(UITheme.PRIMARY_BLUE);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        // Basic Validation
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your username.",
                    "Input Error", JOptionPane.WARNING_MESSAGE);
            txtUsername.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your password.",
                    "Input Error", JOptionPane.WARNING_MESSAGE);
            txtPassword.requestFocus();
            return;
        }

        // Authenticate via UserDAO
        User user = userDAO.loginUser(username, password);

        if (user != null) {
            JOptionPane.showMessageDialog(this,
                    "Welcome back, " + user.getName() + "!",
                    "Login Successful", JOptionPane.INFORMATION_MESSAGE);

            // Open Dashboard
            DashboardFrame dashboard = new DashboardFrame(user);
            dashboard.setVisible(true);

            // Close login window
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid username or password. Please try again or register a new account.",
                    "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtPassword.requestFocus();
        }
    }

    private void openRegisterScreen() {
        RegisterFrame regFrame = new RegisterFrame(this);
        regFrame.setVisible(true);
        this.setVisible(false);
    }

    public void setPrefilledUsername(String username) {
        txtUsername.setText(username);
        txtPassword.requestFocus();
    }

    private void checkDatabaseConnection() {
        boolean connected = DBConnection.testConnection();
        if (connected) {
            String dbType = DBConnection.getActiveDbType();
            lblStatus.setText("● Online");
            lblStatus.setForeground(UITheme.SUCCESS_GREEN);
            JOptionPane.showMessageDialog(this,
                    "Database Connection OK!\nActive Engine: " + dbType,
                    "Database Status", JOptionPane.INFORMATION_MESSAGE);
        } else {
            lblStatus.setText("● Offline");
            lblStatus.setForeground(UITheme.DANGER_RED);
            JOptionPane.showMessageDialog(this,
                    "Database connection failed!\nPlease check your MySQL service and db.properties settings.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
