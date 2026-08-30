import java.util.List;
import java.util.Scanner;

/**
 * The ATM "front end" - drives the console interaction:
 * login with retry limit, then a menu loop for the logged-in session.
 */
public class ATM {

    private static final int MAX_LOGIN_ATTEMPTS = 3;

    private final Bank bank;
    private final Scanner scanner;
    private Account currentAccount;

    public ATM(Bank bank, Scanner scanner) {
        this.bank = bank;
        this.scanner = scanner;
    }

    /** Runs the whole program: login screen, then (if successful) the session menu. */
    public void start() {
        System.out.println("=====================================");
        System.out.println("      WELCOME TO JAVA CONSOLE ATM     ");
        System.out.println("=====================================");

        if (login()) {
            System.out.println("\nLogin successful. Welcome, " + currentAccount.getHolderName() + "!");
            runMenu();
        } else {
            System.out.println("\nToo many incorrect attempts. Card retained. Access denied.");
        }
    }

    /**
     * Prompts for User ID and PIN, allowing up to MAX_LOGIN_ATTEMPTS tries.
     * Returns true and sets currentAccount on success.
     */
    private boolean login() {
        int attemptsLeft = MAX_LOGIN_ATTEMPTS;

        while (attemptsLeft > 0) {
            System.out.print("\nEnter User ID: ");
            String id = scanner.nextLine().trim();

            System.out.print("Enter PIN: ");
            String pin = scanner.nextLine().trim();

            Account account = bank.authenticate(id, pin);
            if (account != null) {
                currentAccount = account;
                return true;
            }

            attemptsLeft--;
            if (attemptsLeft > 0) {
                System.out.println("Incorrect User ID or PIN. Attempts remaining: " + attemptsLeft);
            }
        }
        return false;
    }

    /** Main session loop: show menu, dispatch on choice, repeat until Quit. */
    private void runMenu() {
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    showTransactionHistory();
                    break;
                case "2":
                    handleWithdraw();
                    break;
                case "3":
                    handleDeposit();
                    break;
                case "4":
                    handleTransfer();
                    break;
                case "5":
                    System.out.println("\nThank you for using Java Console ATM. Goodbye, "
                            + currentAccount.getHolderName() + "!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please choose 1-5.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n----------- MAIN MENU -----------");
        System.out.println("Account: " + currentAccount.getAccountId()
                + "   Balance: $" + String.format("%.2f", currentAccount.getBalance()));
        System.out.println("1. Transaction History");
        System.out.println("2. Withdraw");
        System.out.println("3. Deposit");
        System.out.println("4. Transfer");
        System.out.println("5. Quit");
        System.out.print("Choose an option: ");
    }

    private void showTransactionHistory() {
        List<Transaction> history = currentAccount.getHistory();
        System.out.println("\n----- TRANSACTION HISTORY -----");
        if (history.isEmpty()) {
            System.out.println("No transactions yet this session.");
            return;
        }
        int i = 1;
        for (Transaction t : history) {
            System.out.println(i + ". " + t);
            i++;
        }
    }

    private void handleWithdraw() {
        double amount = promptForAmount("Enter amount to withdraw: ");
        if (amount <= 0) {
            System.out.println("Amount must be greater than zero.");
            return;
        }
        if (currentAccount.withdraw(amount)) {
            System.out.printf("Withdrawal successful. New balance: $%.2f%n", currentAccount.getBalance());
        } else {
            System.out.println("Insufficient Funds");
        }
    }

    private void handleDeposit() {
        double amount = promptForAmount("Enter amount to deposit: ");
        if (amount <= 0) {
            System.out.println("Amount must be greater than zero.");
            return;
        }
        currentAccount.deposit(amount);
        System.out.printf("Deposit successful. New balance: $%.2f%n", currentAccount.getBalance());
    }

    private void handleTransfer() {
        System.out.print("Enter recipient account ID: ");
        String recipientId = scanner.nextLine().trim();

        if (recipientId.equals(currentAccount.getAccountId())) {
            System.out.println("You cannot transfer to your own account.");
            return;
        }
        if (!bank.accountExists(recipientId)) {
            System.out.println("Recipient account does not exist.");
            return;
        }

        double amount = promptForAmount("Enter amount to transfer: ");
        if (amount <= 0) {
            System.out.println("Amount must be greater than zero.");
            return;
        }

        if (currentAccount.getBalance() < amount) {
            System.out.println("Insufficient Funds");
            return;
        }

        boolean success = bank.transfer(currentAccount, recipientId, amount);
        if (success) {
            System.out.printf("Transfer successful. New balance: $%.2f%n", currentAccount.getBalance());
        } else {
            System.out.println("Transfer failed. Insufficient Funds");
        }
    }

    /** Reads a dollar amount from the console, guarding against non-numeric input. */
    private double promptForAmount(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount entered.");
            return -1;
        }
    }
}
