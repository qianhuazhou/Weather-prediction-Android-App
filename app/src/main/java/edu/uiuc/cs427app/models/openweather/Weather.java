package edu.uiuc.cs427app.models.openweather;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;

/**
 * Represents the full weather response from the OpenWeather API.
 * <p>
 * This includes geographic coordinates, weather conditions, temperature details,
 * wind information, and cloud cover.
 */
public class Weather {

    /**
     * This class represents a coordinate with latitude and longitude
     */
    public static class Coord {
        @SerializedName("lat")
        private final Double latitude;

        @SerializedName("lon")
        private final Double longitude;

        /**
         * Get the longitude of this coordinate
         * @return the longitude
         */
        public Double getLongitude() {
            return longitude;
        }

        /**
         * Get the latitude of this coordinate
         * @return the latitude
         */
        public Double getLatitude() {
            return latitude;
        }

        /**
         * Constructs a Coord object with latitude and longitude.
         *
         * @param latitude  The latitude coordinate.
         * @param longitude The longitude coordinate.
         */
        public Coord(Double latitude, Double longitude) {
            this.latitude = latitude;
            this.longitude = longitude;
        }

        @NonNull
        @Override
        public String toString() {
            return "Coord{" +
                    "latitude=" + latitude +
                    ", longitude=" + longitude +
                    '}';
        }
    }

    /**
     * Describes general weather conditions, such as rain, clouds, etc.
     */
    public static class WeatherDescription {

        @SerializedName("id")
        private final int id;

        public String getMain() {
            return main;
        }

        @SerializedName("main")
        private final String main;

        public String getDescription() {
            return description;
        }

        @SerializedName("description")
        private final String description;

        @SerializedName("icon")
        private final String icon;

        public String getIcon() {
            return icon;
        }

        public int getId() {
            return id;
        }

        /**
         * Constructs a WeatherDescription object.
         *
         * @param id          The weather condition ID.
         * @param main        The group of weather parameters (e.g., Rain, Clear).
         * @param description Description of the weather condition.
         * @param icon        Icon ID for weather visualization.
         */
        public WeatherDescription(int id, String main, String description, String icon) {
            this.id = id;
            this.main = main;
            this.description = description;
            this.icon = icon;
        }

        @NonNull
        @Override
        public String toString() {
            return "Weather{" +
                    "id=" + id +
                    ", main='" + main + '\'' +
                    ", description='" + description + '\'' +
                    ", icon='" + icon + '\'' +
                    '}';
        }
    }


    /**
     * Represents detailed temperature and pressure information.
     */
    public static class WeatherDetails {
        @SerializedName("temp")
        private final Double temp;

        @SerializedName("feels_like")
        private final Double feelsLike;

        @SerializedName("temp_min")
        private final Double tempMin;

        @SerializedName("temp_max")
        private final Double tempMax;

        @SerializedName("pressure")
        private final int pressure;

        @SerializedName("humidity")
        private final int humidity;

        /**
         * Get the actual temperature
         * @return the actual temperature
         */
        public Double getTemp() {
            return temp;
        }

        /**
         * Get the feels like temperature
         * @return the feels like temperature
         */
        public Double getFeelsLike() {
            return feelsLike;
        }

        /**
         * Get the min temperature
         * @return the min temperature
         */
        public Double getTempMin() {
            return tempMin;
        }

        /**
         * Get the max temperature
         * @return the max temperature
         */
        public Double getTempMax() {
            return tempMax;
        }

        /**
         * Get the atmospheric pressure on the sea level, hPa
         * @return the atmospheric pressure on the sea level in hPa
         */
        public int getPressure() {
            return pressure;
        }

        /**
         * Get the humidity percentage
         * @return the humidity percentage
         */
        public int getHumidity() {
            return humidity;
        }

        /**
         * Get the atmospheric pressure on the sea level, hPa
         * @return the atmospheric pressure on the sea level, hPa
         */
        public int getSeaLevel() {
            return seaLevel;
        }

        /**
         * Get the atmospheric pressure on the ground level, hPa
         * @return the atmospheric pressure on the ground level, hPa
         */
        public int getGroundLevel() {
            return groundLevel;
        }

        /**
         * Constructs a WeatherDetails object.
         *
         * @param temp        Actual temperature.
         * @param feelsLike   Perceived temperature.
         * @param tempMin     Minimum temperature.
         * @param tempMax     Maximum temperature.
         * @param pressure    Atmospheric pressure.
         * @param humidity    Humidity percentage.
         * @param seaLevel    Sea level pressure.
         * @param groundLevel Ground level pressure.
         */
        public WeatherDetails(Double temp, Double feelsLike, Double tempMin, Double tempMax, int pressure, int humidity, int seaLevel, int groundLevel) {
            this.temp = temp;
            this.feelsLike = feelsLike;
            this.tempMin = tempMin;
            this.tempMax = tempMax;
            this.pressure = pressure;
            this.humidity = humidity;
            this.seaLevel = seaLevel;
            this.groundLevel = groundLevel;
        }

        @SerializedName("sea_level")
        private final int seaLevel;

        @SerializedName("grnd_level")
        private final int groundLevel;

        @NonNull
        @Override
        public String toString() {
            return "WeatherDetails{" +
                    "temp=" + temp +
                    ", feelsLike=" + feelsLike +
                    ", tempMin=" + tempMin +
                    ", tempMax=" + tempMax +
                    ", pressure=" + pressure +
                    ", humidity=" + humidity +
                    ", seaLevel=" + seaLevel +
                    ", groundLevel=" + groundLevel +
                    '}';
        }
    }

    public static class Clouds {
        @SerializedName("all")
        private final int cloudiness;

        /**
         * Constructs a Clouds object.
         *
         * @param cloudiness Cloudiness percentage.
         */
        public Clouds(int cloudiness) {
            this.cloudiness = cloudiness;
        }

        public int getCloudiness() {
            return cloudiness;
        }

        @NonNull
        @Override
        public String toString() {
            return "Clouds{" +
                    "cloudiness=" + cloudiness +
                    '}';
        }
    }

    /**
     * Represents wind speed and direction details.
     */
    public static class WindDetails {
        @SerializedName("speed")
        private final Double speed;

        @SerializedName("deg")
        private final int directionDegrees;

        @SerializedName("gust")
        private final Double gust;

        /**
         * Get the wind speed
         * @return the wind speed
         */
        public Double getSpeed() {
            return speed;
        }

        /**
         * Get the direction of the wind in degrees
         * @return the direction of the wind in degrees
         */
        public int getDirectionDegrees() {
            return directionDegrees;
        }

        /**
         * Get the wind gust
         * @return the wind gust
         */
        public Double getGust() {
            return gust;
        }

        /**
         * Constructs a WindDetails object.
         *
         * @param speed            Wind speed.
         * @param directionDegrees Wind direction in degrees.
         * @param gust             Wind gust.
         */
        public WindDetails(Double speed, int directionDegrees, Double gust) {
            this.speed = speed;
            this.directionDegrees = directionDegrees;
            this.gust = gust;
        }

        @NonNull
        @Override
        public String toString() {
            return "WindDetails{" +
                    "speed=" + speed +
                    ", directionDegrees=" + directionDegrees +
                    ", gust=" + gust +
                    '}';
        }
    }

    /**
     * Returns the coordinates of the location.
     *
     * @return A Coord object.
     */
    public Coord getCoordinates() {
        return coordinates;
    }

    /**
     * Returns the list of weather descriptions.
     *
     * @return A list of WeatherDescription objects.
     */
    public ArrayList<WeatherDescription> getWeathers() {
        return weatherDescriptionList;
    }

    /**
     * Returns temperature and pressure details.
     *
     * @return A WeatherDetails object.
     */
    public WeatherDetails getDetails() {
        return details;
    }

    /**
     * Returns the wind conditions.
     *
     * @return A WindDetails object.
     */
    public WindDetails getWind() {
        return wind;
    }

    /**
     * Returns cloud cover data.
     *
     * @return A Clouds object.
     */
    public Clouds getClouds() { return clouds; }

    @SerializedName("coord")
    private final Coord coordinates;

    @SerializedName("weather")
    private final ArrayList<WeatherDescription> weatherDescriptionList;

    @SerializedName("main")
    private final WeatherDetails details;

    @SerializedName("clouds")
    private final Clouds clouds;

    @SerializedName("wind")
    private final WindDetails wind;


    @Override
    public String toString() {
        return "Weather{" +
                "coordinates=" + coordinates +
                ", weatherDescriptionList=" + weatherDescriptionList +
                ", details=" + details +
                ", clouds=" + clouds +
                ", wind=" + wind +
                '}';
    }

    /**
     * Constructs a Weather object from all subcomponents.
     *
     * @param coordinates             Geographic coordinates.
     * @param weatherDescriptionList  List of weather descriptions.
     * @param details                 Temperature and pressure details.
     * @param clouds                  Cloud cover information.
     * @param wind                    Wind details.
     */

    public Weather(Coord coordinates, ArrayList<WeatherDescription> weatherDescriptionList, WeatherDetails details, Clouds clouds, WindDetails wind) {
        this.coordinates = coordinates;
        this.weatherDescriptionList = weatherDescriptionList;
        this.details = details;
        this.clouds = clouds;
        this.wind = wind;
    }
}
