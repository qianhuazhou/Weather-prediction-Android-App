package edu.uiuc.cs427app.dao;

import java.util.Set;
import edu.uiuc.cs427app.models.User;

/**
 * Data Access Object (DAO) interface for performing operations on user data.
 * <p>
 * Provides methods to insert, update, delete, and query user records in the data store.
 */
public interface UserDao {

    /**
     * Inserts a new user into the data store.
     *
     * @param user The user object to insert.
     */
    void insert(User user);

    /**
     * Updates an existing user in the data store.
     *
     * @param user The user object with updated fields.
     */
    void update(User user);

    /**
     * Deletes a user from the data store based on the user ID.
     *
     * @param userId The ID of the user to delete.
     */
    void deleteById(int userId);

    /**
     * Retrieves a user by their unique ID.
     *
     * @param userId The ID of the user to retrieve.
     * @return The corresponding user, or null if not found.
     */
    User getById(int userId);

    /**
     * Retrieves all users in the data store.
     *
     * @return A set of all user objects.
     */
    Set<User> getAllUsers();
}
