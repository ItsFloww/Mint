import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Simple transaction record for account activities.
 */
public class Transaction {
    private final String id;
    private final String type;
    private final double amount;
    private final String timestamp;
    private final double balanceAfter;

    public Transaction(String id, String type, double amount, double balanceAfter) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    @Override
    public String toString() {
        return "Transaction{" + "id='" + id + '\'' + ", type='" + type + '\'' + ", amount=" + amount + ", balanceAfter=" + balanceAfter + ", timestamp='" + timestamp + '\'' + '}';
    }
}
