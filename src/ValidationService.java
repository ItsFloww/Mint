/**
 * Validates account operations before they are executed.
 */
public class ValidationService {

    private static final double MINIMUM_BALANCE = 1000.0;

    /**
     * Validates that the provided input is a valid numeric currency amount.
     *
     * @param input the textual amount entered by the user
     * @return the parsed numeric amount
     * @throws InvalidTransactionException when the input is empty or not numeric
     */
    public double parseCurrency(String input) throws InvalidTransactionException {
        if (input == null || input.trim().isEmpty()) {
            throw new InvalidTransactionException("Amount cannot be empty.");
        }

        try {
            return Double.parseDouble(input.trim());
        } catch (NumberFormatException ex) {
            throw new InvalidTransactionException("Amount must be numeric.");
        }
    }

    /**
     * Validates that a deposit amount is greater than zero.
     *
     * @param amount the deposit amount
     * @throws InvalidTransactionException when the amount is non-positive
     */
    public void validateDeposit(double amount) throws InvalidTransactionException {
        if (amount <= 0) {
            throw new InvalidTransactionException("Deposit amount must be greater than zero.");
        }
    }

    /**
     * Validates that a withdrawal amount is greater than zero and does not exceed the available balance.
     *
     * @param amount the withdrawal amount
     * @param currentBalance the current account balance
     * @throws InvalidTransactionException when the withdrawal is invalid
     */
    public void validateWithdrawal(double amount, double currentBalance) throws InvalidTransactionException {
        if (amount <= 0) {
            throw new InvalidTransactionException("Withdrawal amount must be greater than zero.");
        }

        if (amount > currentBalance) {
            throw new InvalidTransactionException("Withdrawal exceeds available balance.");
        }

        double remainingBalance = currentBalance - amount;
        if (remainingBalance < MINIMUM_BALANCE) {
            throw new InvalidTransactionException("Withdrawal would break the minimum maintaining balance of PHP 1,000.");
        }
    }

    /**
     * Validates that the account PIN is not blank.
     *
     * @param pin the PIN entered by the user
     * @throws InvalidTransactionException when the PIN is blank
     */
    public void validatePin(String pin) throws InvalidTransactionException {
        if (pin == null || pin.trim().isEmpty()) {
            throw new InvalidTransactionException("PIN is required.");
        }
        String trimmed = pin.trim();
        if (!trimmed.matches("\\d{4}")) {
            throw new InvalidTransactionException("PIN must be exactly 4 digits.");
        }
    }

    /**
     * Validates phone number contains only digits and reasonable length.
     */
    public void validatePhone(String phone) throws InvalidTransactionException {
        if (phone == null || phone.trim().isEmpty()) {
            throw new InvalidTransactionException("Phone number is required.");
        }
        String digits = phone.trim();
        if (!digits.matches("\\d{7,15}")) {
            throw new InvalidTransactionException("Phone number must contain only digits (7-15 characters).");
        }
    }

    /**
     * Validates basic email format presence of '@' and a domain part.
     */
    public void validateEmail(String email) throws InvalidTransactionException {
        if (email == null || email.trim().isEmpty()) {
            throw new InvalidTransactionException("Email is required.");
        }
        String e = email.trim();
        if (!e.contains("@") || e.indexOf('@') == 0 || e.indexOf('@') == e.length() - 1 || !e.substring(e.indexOf('@')).contains(".")) {
            throw new InvalidTransactionException("Email must be a valid address and contain '@'.");
        }
    }
}
