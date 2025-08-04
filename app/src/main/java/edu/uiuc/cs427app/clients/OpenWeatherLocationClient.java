package edu.uiuc.cs427app.clients;

import java.util.List;

import edu.uiuc.cs427app.models.openweather.Location;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Interface for the OpenWeatherAPI location client (to retrieve valid locations given a query string).
 */
public interface OpenWeatherLocationClient {

    /**
     * Gets the list of {@link Location} response from OpenWeatherAPI matching the given query
     * @param name the name of the location to find
     * @param limit the limit of responses to return
     * @return the list of matching {@link Location}
     */
    @GET("geo/1.0/direct")
    Call<List<Location>> getLocations(@Query("q") String name, @Query("limit") int limit);
}