package failureintelligence;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

public class AIClient {

    private static final String OLLAMA_URL =
            "http://localhost:11434/api/chat";

    private static final String MODEL =
            System.getProperty(
                    "ollama.model",
                    "qwen2.5-coder:7b"
            );

    private static final ObjectMapper mapper = new ObjectMapper();

    public static String analyze() {

        try {
            String folderPath = System.getProperty(
                    "failure.logs.path",
                    System.getProperty("user.dir") + "/target/FailureLogs"
            );

            File promptFile = new File(folderPath + "/ai-analysis-prompt.txt");

            String prompt = Files.readString(promptFile.toPath());

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(5, java.util.concurrent.TimeUnit.MINUTES)
                    .writeTimeout(5, java.util.concurrent.TimeUnit.MINUTES)
                    .build();

            Map<String, Object> requestMap = Map.of(
                    "model", MODEL,
                    "messages", List.of(
                            Map.of(
                                    "role", "system",
                                    "content", "You are an expert QA automation failure analyzer. Return ONLY valid JSON."
                            ),
                            Map.of(
                                    "role", "user",
                                    "content", prompt
                            )
                    ),
                    "stream", false,
                    "format", "json",
                    "options", Map.of(
                            "temperature", 0.2,
                            "num_predict", 500
                    )
            );

            String requestJson = mapper.writeValueAsString(requestMap);

            RequestBody body = RequestBody.create(
                    requestJson,
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(OLLAMA_URL)
                    .post(body)
                    .build();

            Response response = client.newCall(request).execute();

            String responseBody = response.body().string();

            System.out.println("Ollama Response Code: " + response.code());
            System.out.println("Ollama Raw Response: " + responseBody);

            if (!response.isSuccessful()) {
                return "{ \"error\": \"Ollama API failed\", \"statusCode\": "
                        + response.code()
                        + ", \"responseBody\": "
                        + mapper.writeValueAsString(responseBody)
                        + " }";
            }

            JsonNode root = mapper.readTree(responseBody);

            return root
                    .path("message")
                    .path("content")
                    .asText();

        } catch (Exception e) {

            e.printStackTrace();

            try {
                return "{ \"error\": "
                        + mapper.writeValueAsString(e.getMessage())
                        + " }";
            } catch (Exception ex) {
                return "{ \"error\": \"Unknown AI error\" }";
            }
        }
    }
}