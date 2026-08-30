package com.reservation;

import javax.swing.*;
import java.awt.*;

/** Cancellation screen: type a PNR, fetch the booking, then confirm removal. */
public class CancellationForm extends JFrame {

    private final JTextField pnrField = new JTextField(16);
    private final JTextArea detailsArea = new JTextArea(9, 30);
    private final JButton fetchBtn = new JButton("Fetch");
    private final JButton cancelBtn = new JButton("Cancel This Reservation");

    private Reservation currentReservation;

    public CancellationForm() {
        super("Cancel Reservation");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        buildUI();
        pack();
        setLocationRelativeTo(null);
    }

    private void buildUI() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("PNR Number:"));
        top.add(pnrField);
        top.add(fetchBtn);

        detailsArea.setEditable(false);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        detailsArea.setText("Enter a PNR and click Fetch to see booking details.");
        JScrollPane scroll = new JScrollPane(detailsArea);

        cancelBtn.setEnabled(false);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.add(cancelBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        fetchBtn.addActionListener(e -> onFetch());
        cancelBtn.addActionListener(e -> onCancel());

        setContentPane(panel);
    }

    private void onFetch() {
        String pnr = pnrField.getText().trim();
        if (pnr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a PNR number.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pnr.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "PNR must be numeric.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Reservation r;
        try {
            r = DBHelper.getReservationByPNR(pnr);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Lookup failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (r == null) {
            detailsArea.setText("No booking found for PNR " + pnr + ".");
            cancelBtn.setEnabled(false);
            currentReservation = null;
            return;
        }

        currentReservation = r;
        detailsArea.setText(String.format(
                "PNR: %s%n" +
                        "Passenger: %s%n" +
                        "Train: %s - %s%n" +
                        "Class: %s%n" +
                        "Date of Journey: %s%n" +
                        "From: %s%n" +
                        "To: %s%n" +
                        "Booked At: %s",
                r.getPnr(), r.getPassengerName(), r.getTrainNumber(), r.getTrainName(),
                r.getClassType(), r.getJourneyDate(), r.getSourceStation(),
                r.getDestinationStation(), r.getBookedAt()));
        cancelBtn.setEnabled(true);
    }

    private void onCancel() {
        if (currentReservation == null) return;

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel booking PNR " + currentReservation.getPnr() + "?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        boolean removed;
        try {
            removed = DBHelper.deleteReservation(currentReservation.getPnr());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Cancellation failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (removed) {
            JOptionPane.showMessageDialog(this, "Booking cancelled successfully.",
                    "Cancelled", JOptionPane.INFORMATION_MESSAGE);
            detailsArea.setText("Enter a PNR and click Fetch to see booking details.");
            pnrField.setText("");
            cancelBtn.setEnabled(false);
            currentReservation = null;
        } else {
            JOptionPane.showMessageDialog(this, "Booking could not be found (it may already be cancelled).",
                    "Not Found", JOptionPane.WARNING_MESSAGE);
        }
    }
}
