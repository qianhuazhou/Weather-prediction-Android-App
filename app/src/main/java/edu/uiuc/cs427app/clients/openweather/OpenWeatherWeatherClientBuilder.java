package edu.uiuc.cs427app.clients.openweather;

import edu.uiuc.cs427app.clients.OpenWeatherWeatherClient;

/**
 * An OpenWeather API HTTP client builder for the weather client.
 */
public class OpenWeatherWeatherClientBuilder extends OpenWeatherClientBuilder<OpenWeatherWeatherClient> {
    public OpenWeatherWeatherClientBuilder() {
        super(OpenWeatherWeatherClient.class);
    }

    @Override
    protected OpenWeatherClientBuilder<OpenWeatherWeatherClient> getThis() {
        return this;
    }
}
