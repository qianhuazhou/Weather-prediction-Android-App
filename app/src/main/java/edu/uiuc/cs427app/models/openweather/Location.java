package edu.uiuc.cs427app.models.openweather;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.Objects;

/**
 * This class represents an OpenWeatherAPI Location response
 *
 * <p> Some locations do not have the concept of a {@link Location#state} so this field is nullable.
 * All other fields should not be null. </p>
 */
public class Location {
    private final String name;

    @Nullable
    private final String state;

    private final String country;

    @SerializedName("lat")
    private final double latitude;

    @SerializedName("lon")
    private final double longitude;

    /**
     * Represents a geographic location returned by the OpenWeather API.
     * <p>
     * Each location contains a name, country, latitude, and longitude.
     * Some locations may also include a state field, which is optional and can be null.
     */
    public Location(String name, @Nullable String state, String country, double latitude, double longitude) {
        this.name = name;
        this.state = state;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /**
     * Returns the name of the location.
     *
     * @return The location name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the state of the location, or null if not applicable.
     *
     * @return The state name or null.
     */
    @Nullable
    public String getState() {
        return state;
    }

    /**
     * Returns the country code of the location.
     *
     * @return The country code.
     */
    public String getCountry() {
        return country;
    }

    /**
     * Returns the latitude coordinate of the location.
     *
     * @return The latitude.
     */
    public double getLatitude() {
        return latitude;
    }

    /**
     * Returns the longitude coordinate of the location.
     *
     * @return The longitude.
     */
    public double getLongitude() {
        return longitude;
    }

    /**
     * Returns a string representation of the location for debugging purposes.
     *
     * @return A string summarizing the location fields.
     */
    @NonNull
    @Override
    public String toString() {
        return "Location{" +
                "name='" + name + '\'' +
                ", state='" + state + '\'' +
                ", country='" + country + '\'' +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                '}';
    }

    /**
     * Checks if this Location is equal to another object.
     *
     * @param o The object to compare to.
     * @return True if all fields match; false otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Location location = (Location) o;
        return Double.compare(latitude, location.latitude) == 0 && Double.compare(longitude, location.longitude) == 0 && Objects.equals(name, location.name) && Objects.equals(state, location.state) && Objects.equals(country, location.country);
    }

    /**
     * Returns a hash code for this Location based on its fields.
     *
     * @return The hash code.
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, state, country, latitude, longitude);
    }
}
