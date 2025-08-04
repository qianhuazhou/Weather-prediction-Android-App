package edu.uiuc.cs427app.dao;

import edu.uiuc.cs427app.models.UserSettings;
import edu.uiuc.cs427app.models.Theme;

/**
 * Data Access Object (DAO) interface for managing user settings.
 * <p>
 * Provides methods to insert, update, retrieve, and delete user-specific settings such as theme preferences.
 */
public interface UserSettingDao {

    /**
     * Inserts a new settings entry for the specified user.
     *
     * @param userId   The ID of the user.
     * @param settings The settings object to associate with the user.
     */
    void insert(String userId, UserSettings settings);

    /**
     * Updates the theme preference for the specified user.
     *
     * @param userId The ID of the user.
     * @param theme  The new theme to apply.
     */
    void updateTheme(String userId, Theme theme);

    /**
     * Retrieves the settings associated with the specified user.
     *
     * @param userId The ID of the user.
     * @return The corresponding UserSettings object, or null if not found.
     */
    UserSettings getByUserId(String userId);

    /**
     * Deletes the settings associated with the specified user.
     *
     * @param userId The ID of the user.
     */
    void deleteByUserId(String userId);
}
