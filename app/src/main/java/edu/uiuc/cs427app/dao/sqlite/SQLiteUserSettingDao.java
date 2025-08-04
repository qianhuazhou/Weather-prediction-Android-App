package edu.uiuc.cs427app.dao.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import edu.uiuc.cs427app.MyDatabaseHelper;
import edu.uiuc.cs427app.dao.UserSettingDao;
import edu.uiuc.cs427app.models.Theme;
import edu.uiuc.cs427app.models.UserSettings;

/**
 * SQLite implementation of the {@code UserSettingDao} interface.
 * <p>
 * Manages CRUD operations for user settings in a local SQLite database,
 * including inserting, updating, retrieving, and deleting settings such as theme preferences.
 */
public class SQLiteUserSettingDao implements UserSettingDao {
    private final SQLiteDatabase db;

    /**
     * Constructs a new {@code SQLiteUserSettingDao} with the given database helper.
     *
     * @param dbHelper An instance of {@code MyDatabaseHelper} used to access the writable database.
     */
    public SQLiteUserSettingDao(MyDatabaseHelper dbHelper) {
        this.db = dbHelper.getWritableDatabase();
    }

    /**
     * Inserts a new settings record for a user.
     *
     * @param userId   The ID of the user.
     * @param settings The user settings to store.
     */
    @Override
    public void insert(String userId, UserSettings settings) {
        ContentValues values = new ContentValues();
        values.put(MyDatabaseHelper.COLUMN_SETTING_USER_ID, userId);
        values.put(MyDatabaseHelper.COLUMN_THEME, settings.getTheme().name());

        db.insert(MyDatabaseHelper.TABLE_USER_SETTINGS, null, values);
    }

    /**
     * Updates the theme for a specific user.
     *
     * @param userId The ID of the user.
     * @param theme  The new theme to apply.
     */
    @Override
    public void updateTheme(String userId, Theme theme) {
        ContentValues values = new ContentValues();
        values.put(MyDatabaseHelper.COLUMN_THEME, theme.name());

        db.update(MyDatabaseHelper.TABLE_USER_SETTINGS, values,
                MyDatabaseHelper.COLUMN_SETTING_USER_ID + " = ?",
                new String[]{String.valueOf(userId)});
    }

    /**
     * Retrieves the settings for a specific user.
     *
     * @param userId The ID of the user.
     * @return The {@code UserSettings} object for the user, or default settings if not found.
     */
    @Override
    public UserSettings getByUserId(String userId) {
        String query = "SELECT * FROM " + MyDatabaseHelper.TABLE_USER_SETTINGS + " WHERE "
                + MyDatabaseHelper.COLUMN_SETTING_USER_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            String themeName = cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_THEME));
            cursor.close();
            return new UserSettings(Theme.valueOf(themeName));
        }

        cursor.close();
        return new UserSettings(); // fallback to default
    }

    /**
     * Deletes the settings associated with a specific user.
     *
     * @param userId The ID of the user whose settings should be removed.
     */
    @Override
    public void deleteByUserId(String userId) {
        db.delete(MyDatabaseHelper.TABLE_USER_SETTINGS,
                MyDatabaseHelper.COLUMN_SETTING_USER_ID + " = ?",
                new String[]{String.valueOf(userId)});
    }

    /**
     * Closes the underlying database connection.
     */
    public void close() {
        db.close();
    }
}
