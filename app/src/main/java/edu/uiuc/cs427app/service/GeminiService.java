package edu.uiuc.cs427app.service;

import android.util.Log;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import edu.uiuc.cs427app.BuildConfig;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Singleton service for communicating with the Gemini generative language API.
 * <p>
 * Provides methods to send user prompts to Gemini, both synchronously and asynchronously,
 * and parse the resulting response.
 */
public class GeminiService {
    /** Tag for logging errors and debug information. */
    private static final String TAG = "GeminiService";

    /** Gemini API endpoint URL. */
    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent";

    /** Shared OkHttp client for sending requests. */
    private static final OkHttpClient client = new OkHttpClient();

    /** Media type for JSON requests. */
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    /** Thread pool for handling async requests. */
    private static final ExecutorService executor = Executors.newCachedThreadPool();

    /** Singleton instance. */
    private static GeminiService instance;

    /**
     * Private constructor to enforce singleton pattern.
     */
    private GeminiService() {
        // Private constructor for singleton
    }

    /**
     * Returns the singleton instance of GeminiService.
     *
     * @return Singleton instance.
     */
    public static synchronized GeminiService getInstance() {
        if (instance == null) {
            instance = new GeminiService();
        }
        return instance;
    }

    /**
     * Send a prompt to Gemini API synchronously
     * @param prompt The prompt to send
     * @return The response from Gemini or null if there's an error
     */
    public String sendPrompt(String prompt) {
        try {
            JsonObject jsonRequest = buildRequestJson(prompt);
            RequestBody body = RequestBody.create(jsonRequest.toString(), JSON);

            Request request = new Request.Builder()
                    .url(BASE_URL + "?key=" + BuildConfig.GEMINI_API_KEY)
                    .post(body)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    Log.e(TAG, "API call failed: " + response.code() + " - " + response.message());
                    if (response.body() != null) {
                        Log.e(TAG, "Error response: " + response.body().string());
                    }
                    return null;
                }

                if (response.body() == null) {
                    return null;
                }

                String responseData = response.body().string();
                return parseResponse(responseData);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error sending prompt to Gemini", e);
            return null;
        }
    }

    /**
     * Send a prompt to Gemini API asynchronously
     * @param prompt The prompt to send
     * @return A Future that will contain the response
     */
    public Future<String> sendPromptAsync(String prompt) {
        return executor.submit(new Callable<String>() {
            @Override
            public String call() {
                return sendPrompt(prompt);
            }
        });
    }

    /**
     * Builds the JSON object required by the Gemini API from the given prompt.
     *
     * @param prompt The prompt string to include in the request.
     * @return A JSON object representing the API request body.
     */
    private JsonObject buildRequestJson(String prompt) {
        JsonObject jsonRequest = new JsonObject();

        // Create contents array with text part
        JsonArray contents = new JsonArray();
        JsonObject content = new JsonObject();
        JsonArray parts = new JsonArray();
        JsonObject part = new JsonObject();

        part.addProperty("text", prompt);
        parts.add(part);

        content.add("parts", parts);
        contents.add(content);

        jsonRequest.add("contents", contents);

        return jsonRequest;
    }

    /**
     * Parses the JSON response returned by the Gemini API.
     *
     * @param jsonResponse The raw JSON string returned by the API.
     * @return The text response from the "parts" section, or {@code null} if parsing fails.
     */
    private String parseResponse(String jsonResponse) {
        try {
            JSONObject responseJson = new JSONObject(jsonResponse);

            if (responseJson.has("candidates")) {
                JSONObject content = responseJson
                        .getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content");

                if (content.has("parts")) {
                    return content
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text");
                }
            }

            Log.e(TAG, "Unexpected response format: " + jsonResponse);
            return null;
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing response", e);
            return null;
        }
    }
}