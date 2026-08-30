import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a single bank account.
 * Fields are private (encapsulation) and only reachable through getters
 * or through controlled operations like deposit()/withdraw().
 */
public class Account {

    private final String accountId;
    private final String pin;
    private final String holderName;
    private double balance;
    private final List<Transaction> history;

    public Account(String accountId, String pin, String holderName, double openingBalance) {
        this.accountId = accountId;
        this.pin = pin;
        this.holderName = holderName;
        this.balance = openingBalance;
        this.history = new ArrayList<>();
    }

    public String getAccountId() {
        return accountId;
    }

    public String getHolderName() {
        return holderName;
    }

    public double getBalance() {
        return balance;
    }

    /** Never expose the raw list - return a read-only view. */
    public List<Transaction> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public boolean checkPin(String enteredPin) {
        return this.pin.equals(enteredPin);
    }

    public void deposit(double amount) {
        balance += amount;
        history.add(new Transaction(Transaction.Type.DEPOSIT, amount, balance, "Cash deposit"));
    }

    /**
     * Attempts a withdrawal. Returns false (and does nothing) if funds are insufficient.
     */
    public boolean withdraw(double amount) {
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        history.add(new Transaction(Transaction.Type.WITHDRAWAL, amount, balance, "Cash withdrawal"));
        return true;
    }

    /** Used internally by Bank.transfer() to debit this account. */
    boolean transferOut(double amount, String toAccountId) {
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        history.add(new Transaction(Transaction.Type.TRANSFER_OUT, amount, balance,
                "To account " + toAccountId));
        return true;
    }

    /** Used internally by Bank.transfer() to credit the recipient. */
    void transferIn(double amount, String fromAccountId) {
        balance += amount;
        history.add(new Transaction(Transaction.Type.TRANSFER_IN, amount, balance,
                "From account " + fromAccountId));
    }
}
