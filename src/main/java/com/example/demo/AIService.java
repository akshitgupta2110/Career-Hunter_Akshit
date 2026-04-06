package com.example.demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;

@Service
public class AIService {

    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30)).build();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private String geminiApiKey = System.getenv("GEMINI_API_KEY") != null ? System.getenv("GEMINI_API_KEY") : "AIzaSyAC0J4D6AtaZiCic7ujCBZxRfwwkBfad9Y"; // Default

    public void setGeminiApiKey(String key) {
        this.geminiApiKey = key;
    }

    public String getGeminiResponse(String prompt) {
        try {
            String requestBody = "{ \"contents\": [{ \"parts\": [{ \"text\": \"" + prompt.replace("\"", "\\\"") + "\" }] }] }";
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=" + geminiApiKey))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode json = objectMapper.readTree(response.body());
            return json.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
        } catch (Exception e) {
            return "AI Error: " + e.getMessage();
        }
    }

    public String analyzeMatch(String profile, String jobDesc) {
        String prompt = "Act as an elite recruiter. Score profile against Job. Format 'Score: XX% | Gaps: [keywords] | Strengths: [keywords]'. Profile: " + profile + " JOB: " + jobDesc;
        return getGeminiResponse(prompt);
    }

    public String generateCVVersion(String profile, String targetJob) {
        String prompt = "Generate a tailored CV summary for this job: " + targetJob + " based on profile: " + profile;
        return getGeminiResponse(prompt);
    }

    public String predictNextTitle(String profile) {
        String prompt = "Based on this career profile, predict the next logical title progression: " + profile;
        return getGeminiResponse(prompt);
    }

    public String extractProfileFromCV(String cvText) {
        // Extract key profile information from CV text
        String prompt = "Extract the following from this CV and return in format: TITLE: [job_title] | FIELD: [industry/field] | LEVEL: [junior/mid/senior/executive] | SKILLS: [comma-separated top 5 skills]\n\nCV:\n" + cvText.substring(0, Math.min(cvText.length(), 1500));
        return getGeminiResponse(prompt);
    }

    public String generateSearchQueries(String profileInfo) {
        // Generate 8 diverse search queries based on extracted profile
        String prompt = "Based on this candidate profile: " + profileInfo + "\n\nGenerate 8 diverse job search queries to find relevant opportunities. Include: same role, advancement roles, related fields, remote versions, international titles, niche specializations. Return as comma-separated list only, no numbers or formatting.";
        return getGeminiResponse(prompt);
    }

    public String scoreJobRelevance(String profileInfo, String jobDescription) {
        // Score a specific job for relevance to the candidate profile (0-100)
        String prompt = "Score how relevant this job is to the candidate profile on a scale of 0-100. Candidate: " + profileInfo + "\n\nJob: " + jobDescription.substring(0, Math.min(jobDescription.length(), 500)) + "\n\nReturn only a number between 0-100.";
        String response = getGeminiResponse(prompt);
        try {
            return response.replaceAll("[^0-9]", "").substring(0, Math.min(3, response.replaceAll("[^0-9]", "").length()));
        } catch (Exception e) {
            return "65"; // Default score if parsing fails
        }
    }
}