package edu.uiuc.cs427app;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import edu.uiuc.cs427app.service.GeminiService;

/**
 * WeatherInsightsActivity displays weather data and uses GeminiService to generate
 * suggested questions and provide detailed answers based on the current weather conditions.
 *
 * Users can view auto-generated weather insights, interact with suggested questions,
 * and retrieve additional information through GeminiService integration.
 */
public class WeatherInsightsActivity extends AppCompatActivity implements View.OnClickListener{

    /** Input field where the user can edit or provide a custom prompt. */
    private EditText promptEditText;

    /** Button to request suggested questions based on the weather prompt. */
    private Button btnGetSuggestions;

    /** Container to dynamically hold suggested question buttons. */
    private LinearLayout questionsLayout;

    /** Displays the detailed answer returned by Gemini for a selected question. */
    private TextView answerTextView;

    // Weather data received from the previous activity
    private String locationName;
    private String timeInfo;
    private String weatherDescription;
    private String temperature;
    private String humidity;
    private String pressure;
    private String wind;

    private String cloudCover;

    private String realFeel;

    /**
     * Initializes the activity, retrieves weather data passed from another activity,
     * sets up the UI elements, and preloads a default prompt.
     *
     * @param savedInstanceState The saved instance state bundle.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather_insights);

        // Get UI references
        promptEditText = findViewById(R.id.promptEditText);
        btnGetSuggestions = findViewById(R.id.btnGetSuggestions);
        questionsLayout = findViewById(R.id.questionsLayout);
        answerTextView = findViewById(R.id.answerTextView);

        // Retrieve weather data passed from DetailsActivity
        locationName = getIntent().getStringExtra("locationName");
        timeInfo = getIntent().getStringExtra("timeInfo");
        weatherDescription = getIntent().getStringExtra("description");
        temperature = getIntent().getStringExtra("temperature");
        humidity = getIntent().getStringExtra("humidity");
        pressure = getIntent().getStringExtra("pressure");
        wind = getIntent().getStringExtra("wind");
        cloudCover = getIntent().getStringExtra("cloudCover");
        realFeel = getIntent().getStringExtra("realfeel");


        // Enable the Up (back) arrow
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true); // Optional
        }

        // Build a default prompt based on the weather details.
        // It includes all available data.
        String defaultPrompt = "Based on the following weather data:\n" +
                "Location: " + locationName + "\n" +
                "Time: " + timeInfo + "\n" +
                "Weather: " + weatherDescription + "\n" +
                "Temperature: " + temperature + "\n" +
                "Real Feel :" + realFeel + "\n" +
                "Humidity: " + humidity + "\n" +
                "Pressure: " + pressure + "\n" +
                "Wind: " + wind + "\n" +
                "Cloud Cover :" +cloudCover+"\n\n"+
                "What insightful questions could a user ask about this weather? ";
        promptEditText.setText(defaultPrompt);

        // Set the button click listener to get suggested questions
        btnGetSuggestions.setOnClickListener(view -> handleGeminiButtonClick());
    }

    /**
     * Sends a prompt to GeminiService and displays suggested questions in button form.
     * Handles both async and fallback sync calls with error handling.
     */
    private void handleGeminiButtonClick() {
        // Get the current prompt text from promptEditText
        String currentText = promptEditText.getText().toString();

        String promptText = currentText + "Return the answer in JSON format like {\"questions\": [\"Question 1\", \"Question 2\"]}.";

        if (promptText.isEmpty()) {
            Toast.makeText(WeatherInsightsActivity.this, "Please enter a prompt first", Toast.LENGTH_SHORT).show();
            return;
        }
       // Toast.makeText(WeatherInsightsActivity.this, "Sending request to Gemini...", Toast.LENGTH_SHORT).show();

        // Use a background thread for the Gemini API call
        new Thread(() -> {
            try {
                GeminiService geminiService = GeminiService.getInstance();
                Log.d("GeminiDebug", "Sending prompt to Gemini: " + promptText);
                Future<String> responseFuture = geminiService.sendPromptAsync(promptText);
                final String response = responseFuture.get();
                Log.d("GeminiDebug", "Response received: " + (response != null ? response : "null"));
                runOnUiThread(() -> {
                    if (response != null && !response.isEmpty()) {
                        // Parse JSON and create clickable question buttons
                        parseAndDisplayQuestions(response);
                    } else {
                        String directResponse = geminiService.sendPrompt(promptText);
                        String errorMessage = "Error: No response from Gemini";
                        if (directResponse == null) {
                            Log.e("GeminiDebug", "Direct API call also returned null");
                        } else {
                            Log.e("GeminiDebug", "Direct API call returned: " + directResponse);
                            errorMessage += "\nDirect response: " + directResponse;
                        }
                        Toast.makeText(WeatherInsightsActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                        Log.e("GeminiDebug", errorMessage);
                    }
                });
            } catch (ExecutionException e) {
                final String errorMsg = "ExecutionException: " + e.getMessage() +
                        (e.getCause() != null ? "\nCause: " + e.getCause().getMessage() : "");
                Log.e("GeminiDebug", errorMsg, e);
                runOnUiThread(() -> Toast.makeText(WeatherInsightsActivity.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show());
            } catch (InterruptedException e) {
                final String errorMsg = "InterruptedException: " + e.getMessage();
                Log.e("GeminiDebug", errorMsg, e);
                runOnUiThread(() -> Toast.makeText(WeatherInsightsActivity.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                final String errorMsg = "Unexpected error: " + e.getClass().getName() + " - " + e.getMessage();
                Log.e("GeminiDebug", errorMsg, e);
                runOnUiThread(() -> Toast.makeText(WeatherInsightsActivity.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    /**
     * Removes markdown code fences (e.g., ```json) from Gemini response if present.
     *
     * @param response The raw Gemini response.
     * @return Cleaned JSON string without markdown formatting.
     */
    private String cleanJsonResponse(String response) {
        if (response == null) return null;
        String cleaned = response.trim();
        // Remove starting markdown fence if present
        if (cleaned.startsWith("```json")) {
            int firstNewline = cleaned.indexOf("\n");
            if (firstNewline != -1) {
                cleaned = cleaned.substring(firstNewline).trim();
            }
        }
        // Remove ending markdown fence if present
        if (cleaned.endsWith("```")) {
            int lastIndex = cleaned.lastIndexOf("```");
            if (lastIndex != -1) {
                cleaned = cleaned.substring(0, lastIndex).trim();
            }
        }
        return cleaned;
    }

    /**
     * Parses the Gemini JSON response and dynamically creates question buttons.
     *
     * @param jsonResponse The raw JSON string containing suggested questions.
     */
    private void parseAndDisplayQuestions(String jsonResponse) {
        try {
            // Clean up the response to remove markdown code fences if present
            String cleanedResponse = cleanJsonResponse(jsonResponse);
            Log.d("GeminiDebug", "Cleaned response: " + cleanedResponse);

            // Parse the cleaned string into a JSONObject
            org.json.JSONObject obj = new org.json.JSONObject(cleanedResponse);
            org.json.JSONArray questionsArray = obj.getJSONArray("questions");

            // Clear any existing question buttons
            questionsLayout.removeAllViews();

            // Dynamically create a button for each question
            for (int i = 0; i < questionsArray.length(); i++) {
                String question = questionsArray.getString(i);
                Button questionButton = new Button(this);
                questionButton.setText(question);
                // Set onClick to request a detailed answer
                questionButton.setOnClickListener(v -> askLLMForAnswer(question));
                questionsLayout.addView(questionButton);
            }
        } catch (org.json.JSONException e) {
            Log.e("GeminiDebug", "JSON parsing error: " + e.getMessage());
           // Toast.makeText(this, "Error parsing suggestions.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Sends a detailed prompt including selected question and weather details to Gemini.
     *
     * @param selectedQuestion The question clicked by the user.
     */
    private void askLLMForAnswer(String selectedQuestion) {
        // Build a prompt including all weather details and the selected question.
        String detailedPrompt = "Based on the following weather details:\n" +
                "Location: " + locationName + "\n" +
                "Time: " + timeInfo + "\n" +
                "Weather: " + weatherDescription + "\n" +
                "Temperature: " + temperature + "\n" +
                "Humidity: " + humidity + "\n" +
                "Pressure: " + pressure + "\n" +
                "Wind: " + wind + "\n\n" +
                "User question: " + selectedQuestion + "\n" +
                "Please provide a detailed answer.";
        //Toast.makeText(this, "Sending detailed request to Gemini...", Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            try {
                GeminiService geminiService = GeminiService.getInstance();
                Future<String> answerFuture = geminiService.sendPromptAsync(detailedPrompt);
                final String answer = answerFuture.get();
                runOnUiThread(() -> {
                    if (answer != null && !answer.isEmpty()) {
                        answerTextView.setText(answer);
                    } else {
                        Toast.makeText(WeatherInsightsActivity.this, "No answer received from Gemini.", Toast.LENGTH_LONG).show();
                    }
                });
            } catch (ExecutionException e) {
                final String errorMsg = "ExecutionException: " + e.getMessage() +
                        (e.getCause() != null ? "\nCause: " + e.getCause().getMessage() : "");
                Log.e("GeminiDebug", errorMsg, e);
                runOnUiThread(() -> Toast.makeText(WeatherInsightsActivity.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show());
            } catch (InterruptedException e) {
                final String errorMsg = "InterruptedException: " + e.getMessage();
                Log.e("GeminiDebug", errorMsg, e);
                runOnUiThread(() -> Toast.makeText(WeatherInsightsActivity.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                final String errorMsg = "Unexpected error: " + e.getClass().getName() + " - " + e.getMessage();
                Log.e("GeminiDebug", errorMsg, e);
                runOnUiThread(() -> Toast.makeText(WeatherInsightsActivity.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show());
            }
        }).start();
    }


    /**
     * Handles click events on views in this activity.
     * Currently unused but required by {@link View.OnClickListener}.
     *
     * @param view The clicked view.
     */
    @Override
    public void onClick(View view) {

    }

    /**
     * Handles back navigation when the up button is clicked.
     *
     * @param item The selected menu item.
     * @return true if the up button was handled.
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed(); // Finish the activity and return to the previous screen.
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

}
