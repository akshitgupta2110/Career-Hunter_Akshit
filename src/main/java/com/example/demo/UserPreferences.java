package com.example.demo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class UserPreferences {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String userId; // For simplicity, use a string like "default"
    private String perplextiyApiKey;
    private String claudeApiKey;
    private String chatgptApiKey;
    private String geminiApiKey; // Already have
    private LocalDateTime createdAt = LocalDateTime.now();

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getPerplextiyApiKey() { return perplextiyApiKey; }
    public void setPerplextiyApiKey(String perplextiyApiKey) { this.perplextiyApiKey = perplextiyApiKey; }
    public String getClaudeApiKey() { return claudeApiKey; }
    public void setClaudeApiKey(String claudeApiKey) { this.claudeApiKey = claudeApiKey; }
    public String getChatgptApiKey() { return chatgptApiKey; }
    public void setChatgptApiKey(String chatgptApiKey) { this.chatgptApiKey = chatgptApiKey; }
    public String getGeminiApiKey() { return geminiApiKey; }
    public void setGeminiApiKey(String geminiApiKey) { this.geminiApiKey = geminiApiKey; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}