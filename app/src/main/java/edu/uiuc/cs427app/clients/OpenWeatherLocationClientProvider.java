package edu.uiuc.cs427app.clients;

import edu.uiuc.cs427app.BuildConfig;
import edu.uiuc.cs427app.clients.openweather.OpenWeatherLocationClientBuilder;
import edu.uiuc.cs427app.clients.openweather.OpenWeatherWeatherClientBuilder;

public class OpenWeatherLocationClientProvider {
    private static OpenWeatherLocationClient client;
    
    public static void setClient(OpenWeatherLocationClient client) {
        OpenWeatherLocationClientProvider.client = client;
    }
    
    public static OpenWeatherLocationClient getClient() {
        if (client != null) {
            return client;
        }
        client = new OpenWeatherLocationClientBuilder().setApiKey(BuildConfig.OPEN_WEATHER_API_KEY).build();
        return client;
    }
}
