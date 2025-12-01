package Users;

/**
 * Abstract base class representing a user in the Internship Placement Management System.
 * This class provides common attributes and functionality for all user types.
 */
public abstract class User {
    private String name;
    private String userId;
    private String password;
    
    /**
     * Constructor for creating a new User
     * @param name The user's full name
     * @param userId The user's unique identifier
     * @param password The user's password for authentication
     */
    public User(String name, String userId, String password) {
        this.name = name;
        this.userId = userId;
        this.password = password;
    }
    
    // Getters
    public String getName() {
        return name;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public String getPassword() {
        return password;
    }
    
    // Setters
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Validates the provided password against the stored password
     * @param password The password to validate
     * @return true if password matches, false otherwise
     */
    public boolean validatePassword(String password) {
        return this.password.equals(password);
    }
    
    /**
     * Changes the user's password
     * @param newPassword The new password to set
     */
    public void changePassword(String newPassword) {
        this.password = newPassword;
    }
    
    /**
     * Resets the password to default value
     */
    public void resetPassword() {
        this.password = "password";
    }
    
    @Override
    public String toString() {
        return "User{name='" + name + "', userId='" + userId + "'}";
    }
}
