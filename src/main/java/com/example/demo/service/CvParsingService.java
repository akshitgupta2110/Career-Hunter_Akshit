package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.*;

@Service
public class CvParsingService {
    
    @Autowired private ParsedCvVersionRepository cvVersionRepository;
    @Autowired private ExperienceRepository experienceRepository;
    @Autowired private EducationRepository educationRepository;
    @Autowired private SkillRepository skillRepository;
    
    /**
     * Parse CV from file and extract structured data
     */
    public ParsedCvVersion parseCvFile(MultipartFile file, CandidateProfile profile) throws Exception {
        String extractedText = extractTextFromFile(file);
        
        ParsedCvVersion cvVersion = new ParsedCvVersion();
        cvVersion.setProfile(profile);
        cvVersion.setFileName(file.getOriginalFilename());
        cvVersion.setFileType(getFileType(file.getOriginalFilename()));
        cvVersion.setFileData(file.getBytes());
        cvVersion.setExtractedText(extractedText);
        
        // Parse structured data
        parseExperiences(extractedText, profile);
        parseEducation(extractedText, profile);
        parseSkills(extractedText, profile);
        
        return cvVersionRepository.save(cvVersion);
    }
    
    /**
     * Extract text from PDF, DOCX, or DOC files
     */
    private String extractTextFromFile(MultipartFile file) throws Exception {
        String fileName = file.getOriginalFilename();
        
        if (fileName.endsWith(".pdf")) {
            return extractPdfText(file.getInputStream());
        } else if (fileName.endsWith(".docx")) {
            return extractDocxText(file.getInputStream());
        } else if (fileName.endsWith(".doc")) {
            return extractDocText(file.getInputStream());
        } else {
            throw new IllegalArgumentException("Unsupported file format: " + fileName);
        }
    }
    
    private String extractPdfText(InputStream inputStream) throws IOException {
        StringBuilder text = new StringBuilder();
        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            text.append(stripper.getText(document));
        }
        return text.toString();
    }
    
    private String extractDocxText(InputStream inputStream) throws IOException {
        StringBuilder text = new StringBuilder();
        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                text.append(paragraph.getText()).append("\n");
            }
        }
        return text.toString();
    }
    
    private String extractDocText(InputStream inputStream) throws IOException {
        StringBuilder text = new StringBuilder();
        try (HWPFDocument document = new HWPFDocument(inputStream)) {
            WordExtractor extractor = new WordExtractor(document);
            text.append(extractor.getText());
        }
        return text.toString();
    }
    
    private String getFileType(String fileName) {
        if (fileName.endsWith(".pdf")) return "PDF";
        if (fileName.endsWith(".docx")) return "DOCX";
        if (fileName.endsWith(".doc")) return "DOC";
        return "UNKNOWN";
    }
    
    /**
     * Parse experiences from extracted CV text
     */
    private void parseExperiences(String text, CandidateProfile profile) {
        List<String> lines = Arrays.asList(text.split("\n"));
        
        // Pattern for experience sections (simple heuristic)
        Pattern datePattern = Pattern.compile("(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec).*?\\d{4}");
        Pattern companyPattern = Pattern.compile("(?i)(company|at|worked at|worked for)\\s*:?\\s*(.+?)(?:\\n|$)");
        
        Experience currentExp = null;
        
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            
            // Check if line contains date pattern
            if (datePattern.matcher(line).find()) {
                if (currentExp != null) {
                    experienceRepository.save(currentExp);
                }
                currentExp = new Experience();
                currentExp.setProfile(profile);
                currentExp.setDescription(line);
                parseDatesFromLine(line, currentExp);
            } else if (currentExp != null && !line.isEmpty()) {
                // Add to current description or achievements
                if (line.startsWith("-") || line.startsWith("•")) {
                    currentExp.getAchievements().add(line.replaceFirst("^[-•]\\s*", ""));
                }
            }
        }
        
        if (currentExp != null) {
            experienceRepository.save(currentExp);
        }
    }
    
    private void parseDatesFromLine(String line, Experience exp) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);
        Pattern datePattern = Pattern.compile("(\\b(?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)\\w*\\s+\\d{4})");
        Matcher matcher = datePattern.matcher(line);
        
        if (matcher.find()) {
            try {
                exp.setStartDate(LocalDate.parse("01 " + matcher.group(1), DateTimeFormatter.ofPattern("dd MMM yyyy")));
            } catch (Exception e) {
                // Skip on parse error
            }
        }
    }
    
    /**
     * Parse education from extracted CV text
     */
    private void parseEducation(String text, CandidateProfile profile) {
        List<String> lines = Arrays.asList(text.split("\n"));
        Pattern degreePattern = Pattern.compile("(?i)(B\\.?Sc|B\\.?Tech|M\\.?Sc|M\\.?Tech|MBA|BA|BS|MA|MS|BCA|MCA|B\\.?Com|M\\.?Com)");
        
        Education currentEducation = null;
        
        for (String line : lines) {
            line = line.trim();
            if (degreePattern.matcher(line).find()) {
                if (currentEducation != null) {
                    educationRepository.save(currentEducation);
                }
                currentEducation = new Education();
                currentEducation.setProfile(profile);
                currentEducation.setDescription(line);
                
                Matcher degreeMatcher = degreePattern.matcher(line);
                if (degreeMatcher.find()) {
                    currentEducation.setDegree(degreeMatcher.group(1));
                }
            }
        }
        
        if (currentEducation != null) {
            educationRepository.save(currentEducation);
        }
    }
    
    /**
     * Parse skills from extracted CV text
     */
    private void parseSkills(String text, CandidateProfile profile) {
        List<String> commonSkills = Arrays.asList(
            "Java", "Python", "JavaScript", "SQL", "Spring", "React", "Angular",
            "AWS", "Docker", "Kubernetes", "Git", "Maven", "Gradle",
            "HTML", "CSS", "REST API", "Microservices", "MongoDB", "PostgreSQL",
            "Marketing", "BTL", "Events", "Brand Activation", "Vendor Management",
            "Client Servicing", "Operations", "Project Management", "Leadership"
        );
        
        for (String skill : commonSkills) {
            Pattern pattern = Pattern.compile("(?i)\\b" + Pattern.quote(skill) + "\\b");
            if (pattern.matcher(text).find()) {
                Skill skillObj = new Skill();
                skillObj.setProfile(profile);
                skillObj.setSkillName(skill);
                skillObj.setNormalizedName(skill.toLowerCase().replaceAll("\\s+", ""));
                skillObj.setSkillCategory(categorizeSkill(skill));
                skillObj.setProficiencyLevel("INTERMEDIATE"); // Default
                skillRepository.save(skillObj);
            }
        }
    }
    
    private String categorizeSkill(String skill) {
        String lower = skill.toLowerCase();
        if (lower.contains("java") || lower.contains("python") || lower.contains("script")) return "Technical";
        if (lower.contains("btl") || lower.contains("marketing") || lower.contains("brand")) return "Domain";
        if (lower.contains("aws") || lower.contains("docker") || lower.contains("kubernetes")) return "Tool";
        if (lower.contains("leadership") || lower.contains("management")) return "Soft";
        return "Technical";
    }
}
