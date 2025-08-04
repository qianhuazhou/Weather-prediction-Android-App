package edu.uiuc.cs427app.clients.openweather;

import edu.uiuc.cs427app.clients.OpenWeatherLocationClient;

/**
 * An OpenWeather API HTTP client builder for the location client.
 */
public class OpenWeatherLocationClientBuilder extends OpenWeatherClientBuilder<OpenWeatherLocationClient> {

    public OpenWeatherLocationClientBuilder() {
        super(OpenWeatherLocationClient.class);
    }

    @Override
    protected OpenWeatherClientBuilder<OpenWeatherLocationClient> getThis() {
        return this;
    }
}
