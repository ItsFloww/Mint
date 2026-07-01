import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Account {

    private String accountNumber;
    private double balance;
    private User owner;
    private String pin;
    private final List<Transaction> transactions = new ArrayList<>();

    public Account(String accountNumber, User owner, String pin) {
        this.accountNumber = accountNumber;
        this.owner = owner;
        this.pin = pin;
        this.balance = 5000.0;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public User getOwner() {
        return owner;
    }

    public String getPin() {
        return pin;
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public void deposit(double amount) {
        balance += amount;
    }

    public void withdraw(double amount) {
        balance -= amount;
    }

    /**
     * Records a transaction for this account. GUI or caller should create
     * the Transaction instance (with an id) and pass it here.
     */
    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    @Override
    public String toString() {
        return "Account{" + "accountNumber='" + accountNumber + '\''
                + ", balance=" + balance + ", owner=" + owner + '}';
    }

}
