/**
 * Custom exception used for invalid bank transactions.
 */
public class InvalidTransactionException extends Exception {
    /**
     * Constructs the exception with a descriptive message.
     *
     * @param message the reason the transaction is invalid
     */
    public InvalidTransactionException(String message) {
        super(message);
    }
}
