package enemy_brain;

import java.io.FileInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;

public class NetworkClient {
    // The base endpoint URL for Google's Gemini API
    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";
    private static String fullUrl;
    private static final HttpClient client = HttpClient.newHttpClient();

    // Static block to safely extract the hidden API Key from config.properties
    static {
        Properties prop = new Properties();
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            prop.load(fis);

            // 🌟 Read only the RAW API Key token from your ignored config file
            String apiKey = prop.getProperty("GEMINI_KEY");
            if (apiKey != null) {
                // Combine base endpoint with the local private key safely
                fullUrl = BASE_URL + apiKey.trim();
                System.out.println("🌐 [SECURITY] Gemini secure API endpoint configured successfully!");
            } else {
                System.err.println("⚠️ WARNING: 'GEMINI_KEY' property is missing inside config.properties!");
            }

        } catch (IOException e) {
            System.err.println("❌ ERROR: config.properties file not found in your root directory!");
            e.printStackTrace();
        }
    }

    /**
     * Sends a prompt asynchronously to the Gemini AI API to prevent game freezing.
     * @param prompt The message or combat behavior history passed to the AI.
     * @return A CompletableFuture containing the raw JSON response from Google.
     */
    public static CompletableFuture<String> askAI(String prompt) {
        // Safety check to ensure the key was loaded properly beforehand
        if (fullUrl == null || fullUrl.isEmpty()) {
            return CompletableFuture.completedFuture("Error: API Key is not configured correctly in config.properties");
        }

        // Escape quotes and newlines to keep the raw text safe inside the JSON structure
        String safePrompt = prompt.replace("\"", "\\\"").replace("\n", "\\n");

        // Construct standard Google Gemini JSON payload structure
        String jsonPayload = "{"
                + "\"contents\": [{"
                + "  \"parts\": [{\"text\": \"" + safePrompt + "\"}]"
                + "}]"
                + "}";

        // Build the asynchronous HTTP POST request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(fullUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        // Send the request in the background thread so the game window remains at 60 FPS
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        return response.body(); // Returns full JSON data payload if successful
                    } else {
                        return "Error: Request failed with status code " + response.statusCode() + " | Reason: " + response.body();
                    }
                });
    }
}