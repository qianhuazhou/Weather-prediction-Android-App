package edu.uiuc.cs427app;

import android.content.Context;

import edu.uiuc.cs427app.dao.sqlite.SQLiteUserLocationDao;


/**
 * Singleton class that provides a streamlined interface for accessing
 * DAOs related to user settings and user locations stored in SQLite.
 */
public class DatabaseManager {

    private static DatabaseManager instance;
    private static final String DEFAULT_DB_NAME = "MyApplication.db";
    private final MyDatabaseHelper dbHelper;
    private final SQLiteUserLocationDao sqLiteUserLocationDao;

    /**
     * Private constructor that initializes the DAOs using the application's database helper.
     *
     * @param context The application context used to create the database helper.
     * @param dbName The database name to use - pass in null to use in-memory (for tests)
     */
    public DatabaseManager(Context context, String dbName) {
        dbHelper = new MyDatabaseHelper(context.getApplicationContext(), dbName);
        sqLiteUserLocationDao = new SQLiteUserLocationDao(dbHelper);
    }

    /**
     * Returns the DAO for accessing user locations stored in SQLite.
     *
     * @return An instance of {@link SQLiteUserLocationDao}.
     */
    public SQLiteUserLocationDao getSqLiteUserLocationDao() {
        return sqLiteUserLocationDao;
    }

    /**
     * Retrieves the singleton instance of {@link DatabaseManager}.
     * Initializes the instance if it has not yet been created.
     *
     * @param context The application context used for initialization.
     * @return The singleton instance of {@link DatabaseManager}.
     */
    public static synchronized DatabaseManager getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseManager(context, DEFAULT_DB_NAME);
        }
        return instance;
    }

    /**
     * Set a new DatabaseManager instance (for testing)
     * @param dbManager the instance to set
     */
    public static void setInstance(DatabaseManager dbManager) {
        instance = dbManager;
    }
}
