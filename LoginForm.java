package com.reservation;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/** First screen: username + password, checked against the users table. */
public class LoginForm extends JFrame {

    private final JTextField usernameField = new JTextField(16);
    private final JPasswordField passwordField = new JPasswordField(16);

    public LoginForm() {
        super("Train Reservation System — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        buildUI();
        pack();
        setLocationRelativeTo(null);
    }

    private void buildUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Train Reservation System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; c.anchor = GridBagConstraints.CENTER;
        panel.add(title, c);
        c.gridwidth = 1; c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 1;
        panel.add(new JLabel("Username:"), c);
        c.gridx = 1; c.gridy = 1;
        panel.add(usernameField, c);

        c.gridx = 0; c.gridy = 2;
        panel.add(new JLabel("Password:"), c);
        c.gridx = 1; c.gridy = 2;
        panel.add(passwordField, c);

        JButton loginBtn = new JButton("Login");
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; c.anchor = GridBagConstraints.CENTER;
        panel.add(loginBtn, c);

        JLabel hint = new JLabel("Default login: admin / admin123");
        hint.setFont(hint.getFont().deriveFont(Font.ITALIC, 11f));
        hint.setForeground(Color.GRAY);
        c.gridy = 4;
        panel.add(hint, c);

        getRootPane().setDefaultButton(loginBtn);
        loginBtn.addActionListener(this::onLogin);

        setContentPane(panel);
    }

    private void onLogin(ActionEvent e) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both username and password.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean valid;
        try {
            valid = DBHelper.validateLogin(username, password);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (valid) {
            dispose();
            SwingUtilities.invokeLater(() -> new MainMenuForm(username).setVisible(true));
        } else {
            JOptionPane.showMessageDialog(this,
                    "Access denied: invalid username or password.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
        }
    }
}
