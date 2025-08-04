package edu.uiuc.cs427app.clients;

import edu.uiuc.cs427app.BuildConfig;
import edu.uiuc.cs427app.clients.openweather.OpenWeatherWeatherClientBuilder;

public class OpenWeatherWeatherClientProvider {
    private static OpenWeatherWeatherClient client;
    
    public static void setClient(OpenWeatherWeatherClient client) {
        OpenWeatherWeatherClientProvider.client = client;
    }
    
    public static OpenWeatherWeatherClient getClient() {
        if (client != null) {
            return client;
        }
        client = new OpenWeatherWeatherClientBuilder().setApiKey(BuildConfig.OPEN_WEATHER_API_KEY).build();
        return client;
    }
}
