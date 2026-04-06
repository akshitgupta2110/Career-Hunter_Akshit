package com.example.demo;
import jakarta.persistence.*;

@Entity
public class JobRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String company;
    private String source;
    private String matchScore;
    private String status = "SAVED";
    @Column(length = 2048) private String applyUrl;
    @Column(columnDefinition = "TEXT") private String description;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public String getCompany() { return company; } public void setCompany(String company) { this.company = company; }
    public String getSource() { return source; } public void setSource(String source) { this.source = source; }
    public String getMatchScore() { return matchScore; } public void setMatchScore(String matchScore) { this.matchScore = matchScore; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getApplyUrl() { return applyUrl; } public void setApplyUrl(String applyUrl) { this.applyUrl = applyUrl; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
}