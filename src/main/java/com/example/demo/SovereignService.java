package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class SovereignService {

    @Autowired private AIService aiService;
    @Autowired private UserProfileRepository userProfileRepository;
    @Autowired private ReferenceRepository referenceRepository;

    public String getStrategicTiming() {
        UserProfile profile = userProfileRepository.findTopByOrderByCreatedAtDesc();
        if (profile == null || profile.getBirthDate() == null) return "No birth date set. Update profile for astro-sync.";

        // Simple astrology logic (placeholder - in real app, use proper astro API)
        String sign = profile.getZodiacSign();
        LocalDateTime now = LocalDateTime.now();
        int dayOfWeek = now.getDayOfWeek().getValue(); // 1=Monday
        int hour = now.getHour();

        String timing = "Current Window: ";
        if (sign.equals("Aries") && dayOfWeek == 1) timing += "High Energy - Apply now!";
        else if (hour >= 9 && hour <= 11) timing += "Lucky Hour - Schedule interviews.";
        else timing += "Neutral - Proceed with caution.";

        return timing;
    }

    public String generateReferenceBriefing(Long referenceId, String jobTitle, String company) {
        Reference ref = referenceRepository.findById(referenceId).orElse(null);
        if (ref == null) return "Reference not found.";

        String prompt = "Generate a briefing document for a reference. Reference: " + ref.getName() + " (" + ref.getRelationship() + "). " +
                        "Job: " + jobTitle + " at " + company + ". Include key achievements to emphasize.";
        return aiService.getGeminiResponse(prompt);
    }

    public String generate90DayPlan(String jobTitle, String company) {
        String prompt = "Create a 90-day success plan for a new role as " + jobTitle + " at " + company + ". Include milestones, goals, and strategies.";
        return aiService.getGeminiResponse(prompt);
    }

    public String analyzeCounterOffer(double currentSalary, double counterOffer, double newOffer, String currentCompany, String newCompany) {
        String prompt = "Analyze counter-offer: Current salary $" + currentSalary + " at " + currentCompany +
                        ", Counter $" + counterOffer + ", New offer $" + newOffer + " at " + newCompany +
                        ". Compare growth potential, retention logic. Advise on acceptance.";
        return aiService.getGeminiResponse(prompt);
    }

    public String checkMentalFortitude() {
        UserProfile profile = userProfileRepository.findTopByOrderByCreatedAtDesc();
        if (profile == null) return "No profile found.";

        LocalDateTime lastApp = profile.getLastApplicationDate();
        if (lastApp == null) return "No applications yet. Fatigue: 0%";

        long daysSince = ChronoUnit.DAYS.between(lastApp, LocalDateTime.now());
        int fatigue = Math.min((int)daysSince * 10, 100); // Simple calc
        profile.setSearchFatigueLevel(fatigue);
        userProfileRepository.save(profile);

        if (fatigue > 70) return "High Fatigue (" + fatigue + "%). Suggest 48-hour break or strategy pivot.";
        else return "Fatigue Level: " + fatigue + "%. Proceed.";
    }

    public void updateApplicationDate() {
        UserProfile profile = userProfileRepository.findTopByOrderByCreatedAtDesc();
        if (profile != null) {
            profile.setLastApplicationDate(LocalDateTime.now());
            userProfileRepository.save(profile);
        }
    }
}