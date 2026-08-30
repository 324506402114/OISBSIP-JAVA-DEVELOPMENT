import java.util.Scanner;

/**
 * Entry point. Sets up a Bank with a couple of sample accounts
 * (so you can test Transfer between them) and starts the ATM session.
 *
 * Sample logins for testing:
 *   User ID: 1001   PIN: 1234   (John Doe,  balance $1000.00)
 *   User ID: 1002   PIN: 5678   (Jane Smith, balance $500.00)
 */
public class Main {

    public static void main(String[] args) {
        Bank bank = new Bank();
        bank.addAccount(new Account("1001", "1234", "John Doe", 1000.00));
        bank.addAccount(new Account("1002", "5678", "Jane Smith", 500.00));

        Scanner scanner = new Scanner(System.in);
        ATM atm = new ATM(bank, scanner);
        atm.start();

        scanner.close();
    }
}
