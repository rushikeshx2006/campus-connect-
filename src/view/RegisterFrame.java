package view;

import dao.UserDAO;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * RegisterFrame - Student registration screen for CampusConnect.
 * Performs full client-side validation and creates a new user via UserDAO.
 */
public class RegisterFrame extends JFrame {

    private JTextField txtName;
    private JTextField txtEmail;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;

    private JButton btnRegister;
    private JButton btnBackToLogin;

    private final LoginFrame parentLoginFrame;
    private final UserDAO userDAO = new UserDAO();

    public RegisterFrame(LoginFrame loginFrame) {
        this.parentLoginFrame = loginFrame;

        setTitle("CampusConnect – Student Registration");
        setSize(520, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Handle window close to re-show login
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (parentLoginFrame != null) {
                    parentLoginFrame.setVisible(true);
                }
            }
        });

        initComponents();
    }

    private void initComponents() {
        JPanel contentPanel = new JPanel();
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(new EmptyBorder(30, 45, 30, 45));

        // Header Title
        JLabel lblTitle = new JLabel("Create Student Account");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.PRIMARY_NAVY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Join the CampusConnect network to report and track items");
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Form Fields
        JLabel lblName = UITheme.createFormLabel("Full Name *");
        lblName.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtName = UITheme.createTextField(20);
        txtName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblEmail = UITheme.createFormLabel("College Email Address *");
        lblEmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtEmail = UITheme.createTextField(20);
        txtEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtEmail.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblUsername = UITheme.createFormLabel("Choose Username *");
        lblUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtUsername = UITheme.createTextField(20);
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPassword = UITheme.createFormLabel("Password (min 4 chars) *");
        lblPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPassword = UITheme.createPasswordField(20);
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblConfirm = UITheme.createFormLabel("Confirm Password *");
        lblConfirm.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtConfirmPassword = UITheme.createPasswordField(20);
        txtConfirmPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtConfirmPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Buttons
        btnRegister = UITheme.createPrimaryButton("Create Account");
        btnRegister.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnRegister.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRegister.addActionListener(e -> handleRegistration());

        btnBackToLogin = UITheme.createSecondaryButton("← Back to Login");
        btnBackToLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnBackToLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnBackToLogin.addActionListener(e -> {
            dispose();
            if (parentLoginFrame != null) {
                parentLoginFrame.setVisible(true);
            }
        });

        // Assemble Layout
        contentPanel.add(lblTitle);
        contentPanel.add(lblSub);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        contentPanel.add(lblName);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        contentPanel.add(txtName);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        contentPanel.add(lblEmail);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        contentPanel.add(txtEmail);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        contentPanel.add(lblUsername);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        contentPanel.add(txtUsername);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        contentPanel.add(lblPassword);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        contentPanel.add(txtPassword);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        contentPanel.add(lblConfirm);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        contentPanel.add(txtConfirmPassword);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        contentPanel.add(btnRegister);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(btnBackToLogin);

        add(contentPanel);
    }

    private void handleRegistration() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirmPassword = new String(txtConfirmPassword.getPassword());

        // Field presence validation
        if (name.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "All fields marked with * are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Email basic format validation
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address (e.g., student@campus.edu).",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtEmail.requestFocus();
            return;
        }

        // Username length check
        if (username.length() < 3) {
            JOptionPane.showMessageDialog(this,
                    "Username must be at least 3 characters long.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtUsername.requestFocus();
            return;
        }

        // Password length check
        if (password.length() < 4) {
            JOptionPane.showMessageDialog(this,
                    "Password must be at least 4 characters long.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtPassword.requestFocus();
            return;
        }

        // Password matching check
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                    "Passwords do not match. Please re-enter.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            txtConfirmPassword.setText("");
            txtConfirmPassword.requestFocus();
            return;
        }

        // Username uniqueness check
        if (userDAO.isUsernameTaken(username)) {
            JOptionPane.showMessageDialog(this,
                    "Username '" + username + "' is already registered.\nPlease choose a different username.",
                    "Username Taken", JOptionPane.WARNING_MESSAGE);
            txtUsername.requestFocus();
            return;
        }

        // Create new User object
        User newUser = new User(name, email, username, password);
        boolean success = userDAO.registerUser(newUser);

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Registration Successful!\nYou can now log in with your credentials.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            dispose();
            if (parentLoginFrame != null) {
                parentLoginFrame.setPrefilledUsername(username);
                parentLoginFrame.setVisible(true);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Registration failed due to a database error. Please try again.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
