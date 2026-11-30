package coordinator.api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

/** Sends assignment and team-member information to Gemini to produce a task breakdown. */
public final class TaskPlannerClient {
    private static final String API_KEY_ENV = "GEMINI_API_KEY";
    private static final String MODEL = "gemini-3.1-flash-lite";
    private static final URI ENDPOINT = URI.create(
            "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL + ":generateContent");
    private static final String SYSTEM_INSTRUCTION = """
            You are a group assignment planner. Divide the assignment into clear, actionable parts and assign
            those parts to the provided team members, using their strengths and aiming for a fair workload.
            Use only the provided team members. Preserve the assignment's requirements and constraints.
            Return a readable plan that names each person and the work assigned to them. Briefly state any
            assumptions needed to make the plan. Add brief deadlines for concrete deliverables.
            """;

    private final String apiKey;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public TaskPlannerClient() {
        this(System.getenv(API_KEY_ENV));
    }

    public TaskPlannerClient(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Enter a Gemini API key in the window or set the " + API_KEY_ENV + " environment variable.");
        }
        this.apiKey = apiKey.trim();

        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .build();
        objectMapper = new ObjectMapper();
    }

    /**
     * Requests a balanced task breakdown based on the provided team profiles and assignment.
     *
     * @throws IOException if the request fails or Gemini returns an unusable response
     * @throws InterruptedException if the request is interrupted
     */
    public String splitAssignment(String memberProfiles, String assignment)
            throws IOException, InterruptedException {
        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.putObject("systemInstruction")
                .putArray("parts")
                .addObject()
                .put("text", SYSTEM_INSTRUCTION);

        String prompt = """
                Team member profiles:
                %s

                Assignment:
                %s
                """.formatted(memberProfiles, assignment);

        ObjectNode userContent = requestBody.putArray("contents").addObject();
        userContent.put("role", "user");
        userContent.putArray("parts")
                .addObject()
                .put("text", prompt);

        HttpRequest request = HttpRequest.newBuilder(ENDPOINT)
                .timeout(Duration.ofSeconds(120))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(requestBody)))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String details = response.body();
            if (details.length() > 1000) {
                details = details.substring(0, 1000) + "...";
            }
            throw new IOException("Gemini API returned HTTP " + response.statusCode() + ": " + details);
        }

        JsonNode responseBody = objectMapper.readTree(response.body());
        if (responseBody == null) {
            throw new IOException("Gemini returned an empty response.");
        }
        JsonNode candidates = responseBody.path("candidates");
        if (!candidates.isArray() || candidates.isEmpty()) {
            throw new IOException("Gemini returned no response text. The request may have been blocked.");
        }

        StringBuilder answer = new StringBuilder();
        JsonNode parts = candidates.get(0).path("content").path("parts");
        if (parts.isArray()) {
            for (JsonNode part : parts) {
                JsonNode text = part.get("text");
                if (text != null && text.isTextual()) {
                    if (!answer.isEmpty()) {
                        answer.append('\n');
                    }
                    answer.append(text.asText());
                }
            }
        }

        String result = answer.toString().strip();
        if (result.isEmpty()) {
            throw new IOException("Gemini returned a response without usable text.");
        }
        return result;
    }
}
