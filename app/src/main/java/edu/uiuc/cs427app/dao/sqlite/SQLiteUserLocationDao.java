package edu.uiuc.cs427app.dao.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import edu.uiuc.cs427app.MyDatabaseHelper;
import edu.uiuc.cs427app.dao.UserLocationDao;
import edu.uiuc.cs427app.models.openweather.Location;

import java.util.HashSet;
import java.util.Set;

/**
 * A DAO that allows performing User Location CRUD operations
 */
public class SQLiteUserLocationDao implements UserLocationDao {
    private final SQLiteDatabase db;

    /**
     * Constructor
     * @param dbHelper
     */
    public SQLiteUserLocationDao(MyDatabaseHelper dbHelper) {
        this.db = dbHelper.getWritableDatabase();
    }

    /**
     * Adds a Location for the given userId
     * @param userId
     * @param location
     */
    @Override
    public void insert(String userId, Location location) {
        Log.d(this.getClass().getName(), "Inserting location: " + location + " for user: " + userId);
        ContentValues values = new ContentValues();
        values.put(MyDatabaseHelper.COLUMN_CITY_USER_ID, userId);
        values.put(MyDatabaseHelper.COLUMN_CITY_NAME, location.getName());
        values.put(MyDatabaseHelper.COLUMN_CITY_STATE, location.getState());
        values.put(MyDatabaseHelper.COLUMN_CITY_COUNTRY, location.getCountry());
        values.put(MyDatabaseHelper.COLUMN_CITY_LATITUDE, location.getLatitude());
        values.put(MyDatabaseHelper.COLUMN_CITY_LONGITUDE, location.getLongitude());
        db.insert(MyDatabaseHelper.TABLE_USER_CITIES, null, values);
    }

    /**
     * Deletes a location for the given userId
     * @param userId
     * @param location
     */
    @Override
    public void delete(String userId, Location location) {
        Log.d(this.getClass().getName(), "Deleting location: " + location + " for user: " + userId);
        String query;
        String[] queryArgs;
        if (location.getState() != null) {
            query = MyDatabaseHelper.COLUMN_CITY_USER_ID
                    + " = ? AND " + MyDatabaseHelper.COLUMN_CITY_NAME
                    + " = ? AND " + MyDatabaseHelper.COLUMN_CITY_STATE
                    + " = ? AND " + MyDatabaseHelper.COLUMN_CITY_COUNTRY
                    + " = ? AND " + MyDatabaseHelper.COLUMN_CITY_LATITUDE
                    + " = ? AND " + MyDatabaseHelper.COLUMN_CITY_LONGITUDE + " = ?";
            queryArgs = new String[]{
                    userId,
                    location.getName(),
                    location.getState(),
                    location.getCountry(),
                    String.valueOf(location.getLatitude()),
                    String.valueOf(location.getLongitude())
            };
        } else {
            // if state is null, ? will convert it string, so we omit it
            query = MyDatabaseHelper.COLUMN_CITY_USER_ID
                    + " = ? AND " + MyDatabaseHelper.COLUMN_CITY_NAME
                    + " = ? AND " + MyDatabaseHelper.COLUMN_CITY_COUNTRY
                    + " = ? AND " + MyDatabaseHelper.COLUMN_CITY_LATITUDE
                    + " = ? AND " + MyDatabaseHelper.COLUMN_CITY_LONGITUDE + " = ?";
            queryArgs = new String[]{
                    userId,
                    location.getName(),
                    location.getCountry(),
                    String.valueOf(location.getLatitude()),
                    String.valueOf(location.getLongitude())
            };
        }

        int deleted = db.delete(MyDatabaseHelper.TABLE_USER_CITIES, query, queryArgs);
        Log.d(this.getClass().getName(), "Deleted " + deleted + " rows");
    }

    /**
     * Gets all locations for the given userId
     * @param userId
     * @return
     */
    @Override
    public Set<Location> getByUserId(String userId) {
        Set<Location> locations = new HashSet<>();
        Cursor cursor = db.query(
                MyDatabaseHelper.TABLE_USER_CITIES,
                new String[]{
                        MyDatabaseHelper.COLUMN_CITY_NAME,
                        MyDatabaseHelper.COLUMN_CITY_STATE,
                        MyDatabaseHelper.COLUMN_CITY_COUNTRY,
                        MyDatabaseHelper.COLUMN_CITY_LATITUDE,
                        MyDatabaseHelper.COLUMN_CITY_LONGITUDE,
                },
                MyDatabaseHelper.COLUMN_CITY_USER_ID + " = ?",
                new String[]{userId},
                null,
                null,
                null
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_CITY_NAME));
                String state = cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_CITY_STATE));
                String country = cursor.getString(cursor.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_CITY_COUNTRY));
                double latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_CITY_LATITUDE));
                double longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(MyDatabaseHelper.COLUMN_CITY_LONGITUDE));
                locations.add(new Location(name, state, country, latitude, longitude));
            }
            cursor.close();
        }

        Log.d(this.getClass().getName(), "Retrieved locations: " + locations + " for user: " + userId);
        return locations;
    }

    /**
     * Deletes all cities for the given userId
     * @param userId
     */
    @Override
    public void deleteAllByUserId(String userId) {
        db.delete(MyDatabaseHelper.TABLE_USER_CITIES,
                MyDatabaseHelper.COLUMN_CITY_USER_ID + " = ?",
                new String[]{String.valueOf(userId)});
    }

    /**
     * Closes the database connection.
     */
    public void close() {
        db.close();
    }
}