package edu.uiuc.cs427app.clients.openweather;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * An abstract builder to create a HTTP client of type T for the OpenWeather API.
 */
public abstract class OpenWeatherClientBuilder<T> {
    private final String DEFAULT_BASE_URL = "https://api.openweathermap.org/";
    private String baseUrl = DEFAULT_BASE_URL;
    private String apiKey;
    private final Class<T> interfaceClass;

    /**
     * Constructor that must take the interface class
     * @param interfaceClass the class of the interface to build
     */
    public OpenWeatherClientBuilder(Class<T> interfaceClass) {
        this.interfaceClass = interfaceClass;
    }

    /**
     * Builds the client
     * @return the client
     */
    public T build() {
        if (apiKey == null) {
            throw new IllegalStateException("Open Weather API key must be set!");
        }
        if (interfaceClass == null) {
            throw new IllegalStateException("Must set interface class to use to create the client!");
        }
        return buildRetrofit();
    }

    /**
     * Returns a Retrofit instance that can be used to create a concrete API.
     * @return A configured Retrofit instance for making API calls.
     */
    private T buildRetrofit() {
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        OpenWeatherApiKeyInterceptor apiKeyInterceptor = new OpenWeatherApiKeyInterceptor(apiKey);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .addInterceptor(apiKeyInterceptor)
                .build();

        Gson gson = new GsonBuilder().serializeNulls().create();

        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
                .create(this.interfaceClass);
    }

    /**
     * Sets the base url for the client. If this is not set, the default base URL will be used.
     * @param baseUrl the base url to hit
     * @return a Builder
     */
    public OpenWeatherClientBuilder<T> setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
        return getThis();
    }

    /**
     * Sets the api key for the client
     * @param apiKey the api key to use
     * @return a Builder
     */
    public OpenWeatherClientBuilder<T> setApiKey(String apiKey) {
        this.apiKey = apiKey;
        return getThis();
    }

    protected abstract OpenWeatherClientBuilder<T> getThis();
}

