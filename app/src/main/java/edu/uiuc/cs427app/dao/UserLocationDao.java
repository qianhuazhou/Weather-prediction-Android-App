package edu.uiuc.cs427app.dao;

import java.util.Set;
import edu.uiuc.cs427app.models.openweather.Location;

/**
 * Data Access Object (DAO) interface for managing user-associated locations.
 * <p>
 * Provides methods to insert, delete, and retrieve locations tied to a specific user ID.
 */
public interface UserLocationDao {

    /**
     * Inserts a location for the specified user.
     *
     * @param userId   The ID of the user.
     * @param location The location to associate with the user.
     */
    void insert(String userId, Location location);

    /**
     * Deletes a specific location for the specified user.
     *
     * @param userId   The ID of the user.
     * @param location The location to remove.
     */
    void delete(String userId, Location location);

    /**
     * Retrieves all saved locations for a specific user.
     *
     * @param userId The ID of the user.
     * @return A set of locations associated with the user.
     */
    Set<Location> getByUserId(String userId);

    /**
     * Deletes all locations associated with a specific user.
     *
     * @param userId The ID of the user.
     */
    void deleteAllByUserId(String userId);
}
