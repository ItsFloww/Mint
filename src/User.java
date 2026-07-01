import java.io.Serializable;

/**
 * Represents a bank user who owns an account.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String fullName;
    private String email;
    private String phoneNumber;

    /**
     * Constructs a new user.
     *
     * @param fullName the full name of the user
     * @param email the email address of the user
     * @param phoneNumber the phone number of the user
     */
    public User(String fullName, String email, String phoneNumber) {
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    @Override
    public String toString() {
        return fullName + " (" + email + ")";
    }
}
