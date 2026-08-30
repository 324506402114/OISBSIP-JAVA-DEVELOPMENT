package com.reservation;

import javax.swing.*;
import java.awt.*;

/** Landing screen after login: choose to book or cancel a ticket. */
public class MainMenuForm extends JFrame {

    public MainMenuForm(String username) {
        super("Train Reservation System — Main Menu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));

        JLabel welcome = new JLabel("Welcome, " + username + "!");
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 15f));
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton bookBtn = new JButton("New Reservation");
        JButton cancelBtn = new JButton("Cancel a Reservation (by PNR)");
        JButton logoutBtn = new JButton("Logout");

        for (JButton b : new JButton[]{bookBtn, cancelBtn, logoutBtn}) {
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.setMaximumSize(new Dimension(260, 32));
        }

        panel.add(welcome);
        panel.add(Box.createVerticalStrut(20));
        panel.add(bookBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(cancelBtn);
        panel.add(Box.createVerticalStrut(20));
        panel.add(logoutBtn);

        bookBtn.addActionListener(e -> new ReservationForm().setVisible(true));
        cancelBtn.addActionListener(e -> new CancellationForm().setVisible(true));
        logoutBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
        });

        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
    }
}
