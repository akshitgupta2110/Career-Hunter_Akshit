package com.example.demo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class UserProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    @Column(length = 2048) private String linkedinUrl;
    @Lob private String cvContent;
    private String currentTitle;
    private String targetTitle;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime birthDate; // For astrology
    private String zodiacSign;
    private int searchFatigueLevel = 0; // 0-100
    private LocalDateTime lastApplicationDate;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }
    public String getCvContent() { return cvContent; }
    public void setCvContent(String cvContent) { this.cvContent = cvContent; }
    public String getCurrentTitle() { return currentTitle; }
    public void setCurrentTitle(String currentTitle) { this.currentTitle = currentTitle; }
    public String getTargetTitle() { return targetTitle; }
    public void setTargetTitle(String targetTitle) { this.targetTitle = targetTitle; }
    public LocalDateTime getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDateTime birthDate) { this.birthDate = birthDate; }
    public String getZodiacSign() { return zodiacSign; }
    public void setZodiacSign(String zodiacSign) { this.zodiacSign = zodiacSign; }
    public int getSearchFatigueLevel() { return searchFatigueLevel; }
    public void setSearchFatigueLevel(int searchFatigueLevel) { this.searchFatigueLevel = searchFatigueLevel; }
    public LocalDateTime getLastApplicationDate() { return lastApplicationDate; }
    public void setLastApplicationDate(LocalDateTime lastApplicationDate) { this.lastApplicationDate = lastApplicationDate; }
}