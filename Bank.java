import java.util.HashMap;
import java.util.Map;

/**
 * Represents the bank as a whole: a directory of accounts plus
 * operations that need to touch more than one account at once (transfer).
 */
public class Bank {

    private final Map<String, Account> accounts;

    public Bank() {
        this.accounts = new HashMap<>();
    }

    public void addAccount(Account account) {
        accounts.put(account.getAccountId(), account);
    }

    public Account getAccount(String accountId) {
        return accounts.get(accountId);
    }

    public boolean accountExists(String accountId) {
        return accounts.containsKey(accountId);
    }

    /**
     * Validates a User ID + PIN pair.
     * Returns the matching Account on success, or null on failure.
     */
    public Account authenticate(String accountId, String pin) {
        Account account = accounts.get(accountId);
        if (account != null && account.checkPin(pin)) {
            return account;
        }
        return null;
    }

    /**
     * Transfers money from one account to another.
     * Returns false if the source account has insufficient funds
     * or the recipient account does not exist.
     */
    public boolean transfer(Account from, String toAccountId, double amount) {
        Account to = accounts.get(toAccountId);
        if (to == null) {
            return false;
        }
        if (!from.transferOut(amount, toAccountId)) {
            return false;
        }
        to.transferIn(amount, from.getAccountId());
        return true;
    }
}
