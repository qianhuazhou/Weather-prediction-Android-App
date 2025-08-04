package edu.uiuc.cs427app.clients.openweather;

import androidx.annotation.NonNull;

import java.io.IOException;

import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * This class intercepts the HTTP requests for the OpenWeather client and adds the API key so that
 * the logic of adding an API key is part of the client's responsibility (instead of outside of the
 * client).
 */
public class OpenWeatherApiKeyInterceptor implements Interceptor {
    private final String apiKey;
    
    public OpenWeatherApiKeyInterceptor(String apiKey) {
        this.apiKey = apiKey;
    }
    
    @NonNull
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request req = chain.request();
        HttpUrl baseUrl = req.url();
        
        HttpUrl urlWithApiKey = baseUrl.newBuilder().addQueryParameter("appid", apiKey).build();
        
        Request reqWithApiKey = req.newBuilder().url(urlWithApiKey).build();
        
        return chain.proceed(reqWithApiKey);
    }
}
