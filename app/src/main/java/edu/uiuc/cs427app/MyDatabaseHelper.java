package edu.uiuc.cs427app;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
/**
 * Helper class to manage creation and version management of the local SQLite database.
 * <p>
 * This database stores user accounts, user settings, and user-selected cities.
 */
public class MyDatabaseHelper extends SQLiteOpenHelper {
    private static final int DATABASE_VERSION = 1;

    // Table Names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_USER_SETTINGS = "user_settings";
    public static final String TABLE_USER_CITIES = "users_cities";

    // Column Names (Users)
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_HASHED_PASSWORD = "hashed_password";
    public static final String COLUMN_SETTINGS = "settings";

    // Column Names (User Settings)
    public static final String COLUMN_SETTING_USER_ID = "user_id";
    public static final String COLUMN_THEME = "theme";

    // Column Names (User Cities)
    public static final String COLUMN_CITY_USER_ID = "user_id";
    public static final String COLUMN_CITY_NAME = "name";
    public static final String COLUMN_CITY_STATE = "state";
    public static final String COLUMN_CITY_COUNTRY = "country";
    public static final String COLUMN_CITY_LONGITUDE = "longitude";
    public static final String COLUMN_CITY_LATITUDE = "latitude";

    private static final String CREATE_USER_TABLE_SQL =
            "CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " ("
                    + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COLUMN_USERNAME + " TEXT NOT NULL, "
                    + COLUMN_EMAIL + " TEXT NOT NULL, "
                    + COLUMN_HASHED_PASSWORD + " TEXT NOT NULL, "
                    + COLUMN_SETTINGS + " TEXT"
                    + ");";

    private static final String CREATE_USER_SETTINGS_TABLE_SQL =
            "CREATE TABLE IF NOT EXISTS " + TABLE_USER_SETTINGS + " ("
                    + COLUMN_SETTING_USER_ID + " TEXT NOT NULL, "
                    + COLUMN_THEME + " TEXT NOT NULL, "
                    + "FOREIGN KEY (" + COLUMN_SETTING_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE CASCADE"
                    + ");";

    private static final String CREATE_USER_CITIES_TABLE_SQL =
            "CREATE TABLE IF NOT EXISTS " + TABLE_USER_CITIES + " ("
                    + COLUMN_CITY_USER_ID + " TEXT NOT NULL, "
                    + COLUMN_CITY_NAME + " TEXT NOT NULL, "
                    + COLUMN_CITY_STATE + " TEXT, "
                    + COLUMN_CITY_COUNTRY + " TEXT NOT NULL, "
                    + COLUMN_CITY_LATITUDE + " REAL NOT NULL, "
                    + COLUMN_CITY_LONGITUDE + " REAL NOT NULL, "
                    + "FOREIGN KEY (" + COLUMN_CITY_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE CASCADE"
                    + ");";

    /**
     * Constructs a new instance of {@code MyDatabaseHelper}.
     *
     * @param context The context to use for locating paths to the database.
     * @param dbName The database name to use - pass in null to use in-memory
     */
    public MyDatabaseHelper(Context context, String dbName) {
        super(context, dbName, null, DATABASE_VERSION);
    }

    /**
     * Called when the database is created for the first time.
     * Creates the {@code users}, {@code user_settings}, and {@code users_cities} tables.
     *
     * @param db The database.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USER_TABLE_SQL);
        db.execSQL(CREATE_USER_SETTINGS_TABLE_SQL);
        db.execSQL(CREATE_USER_CITIES_TABLE_SQL);
    }

    /**
     * Called when the database needs to be upgraded.
     * Drops all existing tables and recreates them.
     *
     * @param db         The database.
     * @param oldVersion The old database version.
     * @param newVersion The new database version.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_CITIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_SETTINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }
}


