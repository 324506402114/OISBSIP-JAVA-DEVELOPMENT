package com.reservation;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Booking screen. Train name auto-fills as soon as a train number is
 * picked, since it's looked up straight from the trains table.
 */
public class ReservationForm extends JFrame {

    private final JTextField passengerNameField = new JTextField(18);
    private final JComboBox<String> trainNumberBox;
    private final JTextField trainNameField = new JTextField(18);
    private final JComboBox<String> classTypeBox = new JComboBox<>(
            new String[]{"Sleeper", "AC 3 Tier", "AC 2 Tier", "AC First Class", "General"});
    private final JSpinner journeyDateSpinner;
    private final JTextField sourceField = new JTextField(18);
    private final JTextField destinationField = new JTextField(18);

    public ReservationForm() {
        super("New Reservation");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        List<String> trainNumbers = DBHelper.getAllTrainNumbers();
        trainNumberBox = new JComboBox<>(trainNumbers.toArray(new String[0]));

        // Date spinner defaulting to today, only date component shown.
        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        journeyDateSpinner = new JSpinner(dateModel);
        journeyDateSpinner.setEditor(new JSpinner.DateEditor(journeyDateSpinner, "yyyy-MM-dd"));

        trainNameField.setEditable(false);
        trainNameField.setBackground(new Color(240, 240, 240));

        buildUI();
        refreshTrainName();
        pack();
        setLocationRelativeTo(null);
    }

    private void buildUI() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        int row = 0;
        addRow(form, c, row++, "Passenger Name:", passengerNameField);
        addRow(form, c, row++, "Train Number:", trainNumberBox);
        addRow(form, c, row++, "Train Name:", trainNameField);
        addRow(form, c, row++, "Class:", classTypeBox);
        addRow(form, c, row++, "Date of Journey:", journeyDateSpinner);
        addRow(form, c, row++, "Source Station:", sourceField);
        addRow(form, c, row++, "Destination Station:", destinationField);

        JButton bookBtn = new JButton("Book Ticket");
        c.gridx = 0; c.gridy = row; c.gridwidth = 2; c.anchor = GridBagConstraints.CENTER;
        form.add(bookBtn, c);

        trainNumberBox.addActionListener(e -> refreshTrainName());
        bookBtn.addActionListener(e -> onBook());

        setContentPane(form);
    }

    private void addRow(JPanel form, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridx = 0; c.gridy = row; c.gridwidth = 1;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        form.add(field, c);
    }

    private void refreshTrainName() {
        String selected = (String) trainNumberBox.getSelectedItem();
        if (selected == null) {
            trainNameField.setText("");
            return;
        }
        String name = DBHelper.getTrainName(selected);
        trainNameField.setText(name != null ? name : "");
    }

    private void onBook() {
        String passengerName = passengerNameField.getText().trim();
        String trainNumber = (String) trainNumberBox.getSelectedItem();
        String trainName = trainNameField.getText().trim();
        String classType = (String) classTypeBox.getSelectedItem();
        String source = sourceField.getText().trim();
        String destination = destinationField.getText().trim();

        // --- validation ---
        if (passengerName.isEmpty()) {
            warn("Please enter the passenger name.");
            return;
        }
        if (trainNumber == null || trainNumber.isEmpty()) {
            warn("Please select a train number.");
            return;
        }
        if (!trainNumber.matches("\\d+")) {
            warn("Train number must be numeric.");
            return;
        }
        if (trainName.isEmpty()) {
            warn("Could not resolve a train name for that train number.");
            return;
        }
        if (source.isEmpty() || destination.isEmpty()) {
            warn("Please enter both source and destination stations.");
            return;
        }
        if (source.equalsIgnoreCase(destination)) {
            warn("Source and destination stations cannot be the same.");
            return;
        }

        Date journeyDate = (Date) journeyDateSpinner.getValue();
        String journeyDateStr = new SimpleDateFormat("yyyy-MM-dd").format(journeyDate);

        Reservation r = new Reservation();
        r.setPassengerName(passengerName);
        r.setTrainNumber(trainNumber);
        r.setTrainName(trainName);
        r.setClassType(classType);
        r.setJourneyDate(journeyDateStr);
        r.setSourceStation(source);
        r.setDestinationStation(destination);

        String pnr;
        try {
            pnr = DBHelper.insertReservation(r);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Booking failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String details = String.format(
                "Booking Confirmed!%n%n" +
                        "PNR: %s%n" +
                        "Passenger: %s%n" +
                        "Train: %s - %s%n" +
                        "Class: %s%n" +
                        "Date of Journey: %s%n" +
                        "From: %s%n" +
                        "To: %s",
                pnr, passengerName, trainNumber, trainName, classType, journeyDateStr, source, destination);

        JOptionPane.showMessageDialog(this, details, "Reservation Confirmed", JOptionPane.INFORMATION_MESSAGE);

        clearForm();
    }

    private void clearForm() {
        passengerNameField.setText("");
        sourceField.setText("");
        destinationField.setText("");
        classTypeBox.setSelectedIndex(0);
        journeyDateSpinner.setValue(new Date());
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.WARNING_MESSAGE);
    }
}
