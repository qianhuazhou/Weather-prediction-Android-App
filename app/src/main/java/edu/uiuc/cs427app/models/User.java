package edu.uiuc.cs427app.models;

/**
 * Represents a user in the application.
 *
 * <p>This class contains user-specific information such as ID, username,
 * email, hashed password, and user settings.</p>
 */
public class User {
    private final long id;
    private final String username;
    private final String email;
    private final String hashedPassword;
    private final UserSettings settings;

    /**
     * Constructs a User with full details, including custom settings.
     *
     * @param id             The unique ID of the user.
     * @param username       The user's display name.
     * @param email          The user's email address.
     * @param hashedPassword The user's hashed password.
     * @param settings       The user's personalized settings.
     */
    public User(
            long id,
            String username,
            String email,
            String hashedPassword,
            UserSettings settings
    ) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.hashedPassword = hashedPassword;
        this.settings = settings;
    }

    /**
     * Constructs a User with default settings.
     *
     * @param id             The unique ID of the user.
     * @param username       The user's display name.
     * @param email          The user's email address.
     * @param hashedPassword The user's hashed password.
     */
    public User(
            long id,
            String username,
            String email,
            String hashedPassword
    ) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.hashedPassword = hashedPassword;
        this.settings = new UserSettings();
    }

    /**
     * Returns the user's username.
     *
     * @return The username.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the user's email address.
     *
     * @return The email address.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Returns the user's hashed password.
     *
     * @return The hashed password.
     */
    public String getHashedPassword() {
        return hashedPassword;
    }

    /**
     * Returns the user's settings.
     *
     * @return The settings object.
     */
    public UserSettings getSettings() {
        return settings;
    }

    /**
     * Returns the user's unique ID.
     *
     * @return The user ID.
     */
    public long getId() {
        return id;
    }
}
