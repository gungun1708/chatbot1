package com.chatbot;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;

public class ChatEngine {
    private String apiKey;
    private final HttpClient httpClient;

    public ChatEngine() {
        this.httpClient = HttpClient.newHttpClient();
        loadConfig();
    }

    private void loadConfig() {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            props.load(fis);
            apiKey = props.getProperty("API_KEY");
        } catch (IOException e) {
            System.err.println("Error loading config.properties: " + e.getMessage());
        }
    }

    public String getResponse(String input) {
        if (apiKey == null || apiKey.isEmpty() || apiKey.equals("YOUR_API_KEY_HERE")) {
            return "Please set your API_KEY in config.properties to enable advanced answers!";
        }

        try {
            // Using a model alias confirmed directly from your API key's model list
            String modelName = "gemini-flash-latest"; 
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + modelName + ":generateContent?key=" + apiKey;
            
            System.out.println("Calling API: " + modelName); // Debug log

            // Simple JSON payload
            String jsonPayload = """
                {
                  "contents": [{
                    "parts":[{"text": "%s"}]
                  }]
                }
                """.formatted(input.replace("\"", "\\\"").replace("\n", "\\n"));

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return parseGeminiResponse(response.body());
            } else if (response.statusCode() == 404) {
                return "AI Model not found on this endpoint. Trying alternative...";
            } else {
                return "Error from AI: " + response.statusCode() + " - " + response.body();
            }
        } catch (Exception e) {
            return "Connection error: " + e.getMessage();
        }
    }

    private String parseGeminiResponse(String responseBody) {
        try {
            // Very simple parsing for the Gemini response JSON
            // In a real app, use a JSON library like Jackson or Gson
            int startIndex = responseBody.indexOf("\"text\": \"") + 9;
            int endIndex = responseBody.indexOf("\"", startIndex);
            if (startIndex > 8 && endIndex > startIndex) {
                String result = responseBody.substring(startIndex, endIndex);
                // Basic unescape (highly simplified)
                return result.replace("\\n", "\n").replace("\\\"", "\"");
            }
        } catch (Exception e) {
            return "Error parsing response: " + e.getMessage();
        }
        return "I received a response but couldn't understand it.";
    }
}
