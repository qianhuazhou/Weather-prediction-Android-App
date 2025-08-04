package edu.uiuc.cs427app.clients;

import java.util.List;

import edu.uiuc.cs427app.BuildConfig;
import edu.uiuc.cs427app.clients.openweather.OpenWeatherLocationClientBuilder;
import edu.uiuc.cs427app.clients.openweather.OpenWeatherWeatherClientBuilder;
import edu.uiuc.cs427app.models.openweather.Location;
import edu.uiuc.cs427app.models.openweather.Weather;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Interface for the OpenWeatherAPI weather client
 */
public interface OpenWeatherWeatherClient {

    /**
     * Fetch a {@link Weather} response from OpenWeatherAPI.
     *
     * @param latitude the latitude of the location
     * @param longitude the longitude of the location
     * @param units the units to use. Valid units include "imperial", "standard", and "metric"
     * @return the {@link Weather} response for the given location
     */
    @GET("data/2.5/weather")
    Call<Weather> getWeather(@Query("lat") Double latitude, @Query("lon") Double longitude, @Query("units") String units);
}

