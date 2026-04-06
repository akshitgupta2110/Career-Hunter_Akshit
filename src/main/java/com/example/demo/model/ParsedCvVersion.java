package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "parsed_cv_versions")
public class ParsedCvVersion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    private CandidateProfile profile;
    
    private String fileName;
    private String fileType; // PDF, DOCX, DOC
    
    @Column(columnDefinition = "LONGBLOB")
    private byte[] fileData;
    
    @Column(columnDefinition = "TEXT")
    private String extractedText;
    
    @Column(columnDefinition = "TEXT")
    private String tailorTarget; // Role/company this CV was tailored for
    
    private String versionLabel; // e.g., "BTL Marketing", "Operations", "Base CV"
    
    private Integer atsScore; // 0-100
    
    @Column(columnDefinition = "TEXT")
    private String atsAnalysis; // Details about ATS score
    
    private Boolean isBaseCv;
    private Boolean isAiTailored;
    
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    public ParsedCvVersion() {}
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public CandidateProfile getProfile() { return profile; }
    public void setProfile(CandidateProfile profile) { this.profile = profile; }
    
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    
    public byte[] getFileData() { return fileData; }
    public void setFileData(byte[] fileData) { this.fileData = fileData; }
    
    public String getExtractedText() { return extractedText; }
    public void setExtractedText(String extractedText) { this.extractedText = extractedText; }
    
    public String getTailorTarget() { return tailorTarget; }
    public void setTailorTarget(String tailorTarget) { this.tailorTarget = tailorTarget; }
    
    public String getVersionLabel() { return versionLabel; }
    public void setVersionLabel(String versionLabel) { this.versionLabel = versionLabel; }
    
    public Integer getAtsScore() { return atsScore; }
    public void setAtsScore(Integer atsScore) { this.atsScore = atsScore; }
    
    public String getAtsAnalysis() { return atsAnalysis; }
    public void setAtsAnalysis(String atsAnalysis) { this.atsAnalysis = atsAnalysis; }
    
    public Boolean getIsBaseCv() { return isBaseCv; }
    public void setIsBaseCv(Boolean isBaseCv) { this.isBaseCv = isBaseCv; }
    
    public Boolean getIsAiTailored() { return isAiTailored; }
    public void setIsAiTailored(Boolean isAiTailored) { this.isAiTailored = isAiTailored; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
