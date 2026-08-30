# OISBSIP JAVA INTERNSHIP
TASK 1 · Online Reservation System
Objective: Build a GUI-based train/transport reservation system where users can log in, book tickets, and cancel bookings using a PNR number.
Tech Stack: Java (Swing or JavaFX for GUI), JDBC, MySQL or SQLite
Feature Checklist:
[ ] Login Form: username + password fields; access denied for invalid credentials
[ ] Reservation Form: fields for passenger name, train number, train name (auto-populated from train number), class type, date of journey, source station, destination station
[ ] Insert/Book button that saves the reservation to the database and generates a PNR number (auto-generated unique ID)
[ ] Confirmation dialog showing booking details after successful reservation
[ ] Cancellation Form: PNR number input field + Fetch button that retrieves and displays the full booking details
[ ] Confirm cancellation button with an "Are you sure?" dialog; removes the booking from the database on confirmation
[ ] Basic input validation: no empty required fields, valid date format, numeric train number
Self-Sourcing Guideline: Search "Java Swing JDBC login form tutorial" on YouTube for GUI and database connection patterns. For database setup, search "SQLite Java JDBC Maven setup" (SQLite requires no separate server). Reference the official Java documentation for JFrame, JTextField, JComboBox, and PreparedStatement for SQL injection prevention.

TASK 3 · ATM Interface
Objective: Build a console-based simulation of an ATM machine that allows users to authenticate with a PIN and perform standard banking transactions.
Tech Stack: Java (console application, Object-Oriented design with multiple classes)
Feature Checklist:
[ ] Startup prompt for User ID and PIN; deny access after 3 incorrect attempts
[ ] Main menu displayed after successful login with the following options:
[ ] 1. Transaction History — display a log of all past transactions in the current session
[ ] 2. Withdraw — prompt for amount; validate sufficient balance; update balance; log transaction
[ ] 3. Deposit — prompt for amount; update balance; log transaction
[ ] 4. Transfer — prompt for recipient account ID and amount; validate balance; update both accounts; log transaction
[ ] 5. Quit — display a goodbye message and exit
[ ] Balance check before any withdrawal or transfer; display "Insufficient Funds" if balance is too low
[ ] All transactions stored in an ArrayList and displayed clearly in Transaction History
[ ] At least 5 distinct Java classes: ATM, Account, Transaction, Bank, Main
Self-Sourcing Guideline: Search "Java ATM machine project OOP tutorial" on YouTube. This project is a classic OOP exercise — study how to use encapsulation (private fields + getters/setters), ArrayList for history, and switch-case for the menu system. Reference GeeksForGeeks or Javatpoint for Java OOP concepts.

TASK 4 · Online Examination System
Objective: Build a GUI-based examination system where students log in, answer multiple-choice questions within a timer, and are auto-submitted when time runs out.
Tech Stack: Java, Swing (GUI)
Feature Checklist:
[ ] Login screen: username + password; on success, load the exam interface
[ ] Profile update screen: allow the user to change their display name and password before starting
[ ] Exam screen: displays one MCQ at a time with 4 radio button options
[ ] Navigation: Next and Previous buttons to move between questions
[ ] Countdown timer visible at all times (e.g., 30 minutes); auto-submits the exam when it reaches zero
[ ] Manual submit button with a confirmation dialog
[ ] Result screen: displays score (X out of Y), time taken, and a breakdown of correct/incorrect answers
[ ] Session management: clicking the window's close button during an exam triggers a "Are you sure you want to quit?" dialog
[ ] Logout button on the result screen that returns to the login screen
Self-Sourcing Guideline: Search "Java Swing MCQ exam timer tutorial" on YouTube. Key components: javax.swing.Timer for the countdown, ButtonGroup + JRadioButton for MCQ options, CardLayout for switching between screens. Look for examples on GitHub by searching "java-quiz-application swing





