package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "interview_preps")
public class InterviewPrep {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    private CandidateProfile profile;
    
    private String roleName;
    private String roleLevel;
    
    private String questionText;
    @Column(columnDefinition = "TEXT")
    private String expectedAnswerGuide;
    
    @Column(columnDefinition = "LONGBLOB")
    private byte[] candidateAudioResponse; // WAV/MP3
    
    @Column(columnDefinition = "TEXT")
    private String candidateTextResponse;
    
    @Column(columnDefinition = "TEXT")
    private String aiFeedback;
    
    private Integer confidenceScore; // 0-100
    private Integer contentScore; // 0-100
    private Integer deliveryScore; // 0-100
    
    private LocalDateTime practicedAt;
    private Integer attemptNumber;
    
    private LocalDateTime createdAt = LocalDateTime.now();

    public InterviewPrep() {}
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public CandidateProfile getProfile() { return profile; }
    public void setProfile(CandidateProfile profile) { this.profile = profile; }
    
    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    
    public String getRoleLevel() { return roleLevel; }
    public void setRoleLevel(String roleLevel) { this.roleLevel = roleLevel; }
    
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    
    public String getExpectedAnswerGuide() { return expectedAnswerGuide; }
    public void setExpectedAnswerGuide(String expectedAnswerGuide) { this.expectedAnswerGuide = expectedAnswerGuide; }
    
    public byte[] getCandidateAudioResponse() { return candidateAudioResponse; }
    public void setCandidateAudioResponse(byte[] candidateAudioResponse) { this.candidateAudioResponse = candidateAudioResponse; }
    
    public String getCandidateTextResponse() { return candidateTextResponse; }
    public void setCandidateTextResponse(String candidateTextResponse) { this.candidateTextResponse = candidateTextResponse; }
    
    public String getAiFeedback() { return aiFeedback; }
    public void setAiFeedback(String aiFeedback) { this.aiFeedback = aiFeedback; }
    
    public Integer getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(Integer confidenceScore) { this.confidenceScore = confidenceScore; }
    
    public Integer getContentScore() { return contentScore; }
    public void setContentScore(Integer contentScore) { this.contentScore = contentScore; }
    
    public Integer getDeliveryScore() { return deliveryScore; }
    public void setDeliveryScore(Integer deliveryScore) { this.deliveryScore = deliveryScore; }
    
    public LocalDateTime getPracticedAt() { return practicedAt; }
    public void setPracticedAt(LocalDateTime practicedAt) { this.practicedAt = practicedAt; }
    
    public Integer getAttemptNumber() { return attemptNumber; }
    public void setAttemptNumber(Integer attemptNumber) { this.attemptNumber = attemptNumber; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
