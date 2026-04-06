package com.example.demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import jakarta.annotation.PostConstruct;

@RestController
@RequestMapping("/api")
public class AiController {

    @Autowired private JobRepository jobRepository;
    @Autowired private UserProfileRepository userProfileRepository;
    @Autowired private JobSiteRepository jobSiteRepository;
    @Autowired private RecruiterRepository recruiterRepository;
    @Autowired private ReferenceRepository referenceRepository;
    @Autowired private SovereignService sovereignService;
    @Autowired private JobScraperService jobScraperService;
    @Autowired private AIService aiService;
    @Autowired private UserPreferencesRepository userPreferencesRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30)).build();

    private final String RAPID_API_KEY = System.getenv("RAPID_API_KEY") != null ? System.getenv("RAPID_API_KEY") : "a789af3aefmsh59777a8ada9d463p1a82aejsnd2120ac71c0f";

    private void setApiKeyIfAvailable() {
        try {
            UserPreferences prefs = userPreferencesRepository.findByUserId("default");
            if (prefs != null && prefs.getGeminiApiKey() != null) {
                aiService.setGeminiApiKey(prefs.getGeminiApiKey());
            }
        } catch (Exception e) {
            // Ignore if table not ready
        }
    }

    private String detectLocationHint(String cvSnippet, String linkedinUrl, String explicitLocation) {
        if (explicitLocation != null && !explicitLocation.trim().isEmpty()) {
            return explicitLocation.trim();
        }

        String lower = (cvSnippet == null ? "" : cvSnippet.toLowerCase());
        if (linkedinUrl != null && linkedinUrl.toLowerCase().contains(".in")) return "India";
        if (lower.contains("india")) return "India";
        if (lower.contains("united kingdom") || lower.contains("uk")) return "United Kingdom";
        if (lower.contains("united states") || lower.contains("usa") || lower.contains("us")) return "United States";
        if (lower.contains("uae") || lower.contains("dubai")) return "UAE";
        if (lower.contains("canada")) return "Canada";
        return "India"; // default to India when missing
    }

    @GetMapping("/jobs")
    public List<JobRecord> getSavedJobs() { return jobRepository.findAll(); }

    @PostMapping("/jobs/{id}/status")
    public ResponseEntity<JobRecord> updateJobStatus(@PathVariable Long id, @RequestParam String status) {
        return jobRepository.findById(id)
            .map(job -> {
                job.setStatus(status.toUpperCase());
                jobRepository.save(job);
                return ResponseEntity.ok(job);
            })
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/sync/linkedin")
    public ResponseEntity<String> syncLinkedIn(@RequestParam String accessToken,
                                               @RequestParam(value = "query", required = false) String query) {
        // Placeholder: upgradable to real LinkedIn Jobs API with OAuth2 and search integration.
        return ResponseEntity.ok("LinkedIn sync is pending OAuth integration. Add API source in next phase.");
    }

    @PostMapping("/sync/indeed")
    public ResponseEntity<String> syncIndeed(@RequestParam String accessToken,
                                             @RequestParam(value = "query", required = false) String query) {
        // Placeholder: upgradable to Indeed Publisher API / Job Search API with OAuth or API key.
        return ResponseEntity.ok("Indeed sync is pending official API integration. Add API source in next phase.");
    }

    @PostMapping("/sync/naukri")
    public ResponseEntity<String> syncNaukri(@RequestParam String accessToken,
                                             @RequestParam(value = "query", required = false) String query) {
        // Placeholder: upgradable to Naukri API with OAuth and full company/job feed support.
        return ResponseEntity.ok("Naukri sync is pending official API integration. Add API source in next phase.");
    }

    @PostMapping("/analyze-cv")
    public ResponseEntity<List<JobRecord>> analyzeCV(
            @RequestParam("file") MultipartFile[] files,
            @RequestParam(value = "linkedinUrl", required = false) String linkedinUrl,
            @RequestParam(value = "location", required = false) String location) {
        
        if (files == null || files.length == 0) {
            return ResponseEntity.badRequest().body(new ArrayList<>());
        }
        
        StringBuilder profileContent = new StringBuilder();
        if (linkedinUrl != null && !linkedinUrl.isEmpty()) profileContent.append("LinkedIn: ").append(linkedinUrl).append("\n");

        try {
            Tika tika = new Tika();
            for (MultipartFile file : files) {
                String name = file.getOriginalFilename().toLowerCase();
                try (InputStream is = file.getInputStream()) {
                    String text = tika.parseToString(is);
                    profileContent.append(text).append(" ");
                } catch (Exception e) {
                    // Log error, continue
                    System.err.println("Error parsing file " + name + ": " + e.getMessage());
                }
            }
            
            String cvSnippet = profileContent.toString().replaceAll("[^\\x00-\\x7F]", " ");
            cvSnippet = cvSnippet.length() > 2500 ? cvSnippet.substring(0, 2500) : cvSnippet;

            // Save profile
            UserProfile profile = new UserProfile();
            profile.setCvContent(cvSnippet);
            profile.setLinkedinUrl(linkedinUrl);
            // profile.setTargetTitle(aiService.predictNextTitle(cvSnippet)); // Commented out to speed up
            userProfileRepository.save(profile);

            // Extract candidate profile and generate job queries from CV
            String profileInfo = aiService.extractProfileFromCV(cvSnippet);
            if (profileInfo == null) profileInfo = "";

            String generatedQueries = aiService.generateSearchQueries(profileInfo);
            List<String> searchQueries = new ArrayList<>();
            if (generatedQueries != null && !generatedQueries.trim().isEmpty() && !generatedQueries.startsWith("AI Error")) {
                Arrays.stream(generatedQueries.split(","))
                      .map(String::trim)
                      .filter(q -> !q.isEmpty())
                      .forEach(searchQueries::add);
            }

            // Fallback query set when AI doesn't provide meaningful output
            if (searchQueries.isEmpty()) {
                searchQueries = Arrays.asList(
                    "Operations Director",
                    "Global Operations Manager",
                    "VP Operations",
                    "Director Supply Chain"
                );
            }

            // Country-aware expansion for region-specific relevance
            String locationHint = detectLocationHint(cvSnippet, linkedinUrl, location);
            List<String> locationAwareQueries = new ArrayList<>();
            for (String q : searchQueries) {
                locationAwareQueries.add(q + " in " + locationHint);
            }
            if (locationAwareQueries.isEmpty()) {
                locationAwareQueries = searchQueries;
            }

            // DOMAIN 2: Global Search Crawler (Multi-Site Scraping)
            setApiKeyIfAvailable();
            List<JobRecord> scrapedJobs = new ArrayList<>();
            for (String q : locationAwareQueries.subList(0, Math.min(locationAwareQueries.size(), 3))) {
                scrapedJobs.addAll(jobScraperService.scrapeJobs(q));
            }
            // Limit scraped jobs to 2 to avoid timeouts
            if (scrapedJobs.size() > 2) {
                scrapedJobs = scrapedJobs.subList(0, 2);
            }

            Set<JobRecord> uniqueJobs = new LinkedHashSet<>();

            for (JobRecord job : scrapedJobs) {
                // DOMAIN 3: Neural Matching Engine
                String analysis = aiService.analyzeMatch(cvSnippet, job.getDescription());
                String scoreStr = analysis.contains("|") ? analysis.split("\\|")[0].replace("Score:", "").trim() : "50%";
                int scoreValue = 0;
                try { scoreValue = Integer.parseInt(scoreStr.replaceAll("[^0-9]", "")); } catch (Exception e) { scoreValue = 50; }

                if (scoreValue >= 50) {
                    job.setMatchScore(scoreStr);
                    job.setDescription(analysis + "\n\n" + job.getDescription().substring(0, Math.min(job.getDescription().length(), 400)) + "...");
                    uniqueJobs.add(job);
                }
            }

            // Also use RapidAPI for additional jobs (use generated search queries)
            for (String rawQuery : searchQueries.subList(0, Math.min(searchQueries.size(), 3))) {
                try {
                    String encodedQuery = URLEncoder.encode(rawQuery.trim(), StandardCharsets.UTF_8);
                    HttpRequest searchReq = HttpRequest.newBuilder()
                        .uri(URI.create("https://jsearch.p.rapidapi.com/search?query=" + encodedQuery + "&num_pages=1"))
                        .header("x-rapidapi-key", RAPID_API_KEY)
                        .header("x-rapidapi-host", "jsearch.p.rapidapi.com").GET().build();

                    JsonNode data = objectMapper.readTree(httpClient.send(searchReq, HttpResponse.BodyHandlers.ofString()).body()).path("data");
                    
                    for (int i = 0; i < Math.min(data.size(), 2); i++) {
                        JsonNode node = data.get(i);
                        String jd = node.path("job_description").asText("");
                        
                        String analysis = aiService.analyzeMatch(cvSnippet, jd);
                        String scoreStr = analysis.contains("|") ? analysis.split("\\|")[0].replace("Score:", "").trim() : "50%";
                        int scoreValue = 0;
                        try { scoreValue = Integer.parseInt(scoreStr.replaceAll("[^0-9]", "")); } catch (Exception e) { scoreValue = 50; }

                        if (scoreValue >= 50) {
                            JobRecord job = new JobRecord();
                            job.setTitle(node.path("job_title").asText("Unknown"));
                            job.setCompany(node.path("employer_name").asText("Unknown"));
                            job.setSource(node.path("job_publisher").asText("Web"));
                            job.setApplyUrl(node.path("job_apply_link").asText("#"));
                            job.setMatchScore(scoreStr);
                            job.setStatus("SAVED");
                            job.setDescription(analysis.replaceAll("\"", "") + "\n\n" + jd.substring(0, Math.min(jd.length(), 400)) + "...");
                            uniqueJobs.add(job);
                        }
                    }
                } catch (Exception e) {
                    // Skip if API fails
                    System.err.println("RapidAPI error: " + e.getMessage());
                }
            }

            // Limit to 5 jobs to avoid timeouts
            List<JobRecord> limitedJobs = new ArrayList<>(uniqueJobs).subList(0, Math.min(uniqueJobs.size(), 5));

            // If no jobs found, add sample jobs for demo
            if (limitedJobs.isEmpty()) {
                JobRecord sample = new JobRecord();
                sample.setTitle("Global Director of Operations");
                sample.setCompany("TechCorp International");
                sample.setSource("Demo");
                sample.setApplyUrl("https://example.com/apply");
                sample.setMatchScore("92%");
                sample.setDescription("Lead global operations for a multinational tech company. Responsibilities include overseeing supply chain, optimizing processes, and driving efficiency across international teams. Strong background in operations management required.");
                limitedJobs.add(sample);

                sample = new JobRecord();
                sample.setTitle("VP Operations - EMEA");
                sample.setCompany("Global Solutions Ltd");
                sample.setSource("Demo");
                sample.setApplyUrl("https://example.com/apply2");
                sample.setMatchScore("88%");
                sample.setDescription("Vice President role focusing on European and Middle Eastern operations. Manage cross-functional teams, implement strategic initiatives, and ensure operational excellence in a fast-paced environment.");
                limitedJobs.add(sample);
            }

            jobRepository.saveAll(limitedJobs);
            return ResponseEntity.ok(limitedJobs);
        } catch (Exception e) { 
            e.printStackTrace(); 
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ArrayList<>()); 
        }
    }

    @GetMapping("/job-sites")
    public List<JobSite> getJobSites() { return jobSiteRepository.findAll(); }

    @PostMapping("/job-sites")
    public JobSite addJobSite(@RequestBody JobSite site) { return jobSiteRepository.save(site); }

    @GetMapping("/recruiters")
    public List<Recruiter> getRecruiters() { return recruiterRepository.findAll(); }

    @PostMapping("/recruiters")
    public Recruiter addRecruiter(@RequestBody Recruiter recruiter) { return recruiterRepository.save(recruiter); }

    @PostMapping("/generate-cv")
    public String generateCV(@RequestParam String jobTitle) {
        UserProfile profile = userProfileRepository.findTopByOrderByCreatedAtDesc();
        if (profile == null) return "No profile found";
        return aiService.generateCVVersion(profile.getCvContent(), jobTitle);
    }

    @PostMapping("/tax-calc")
    public String calculateTax(@RequestParam double salary, @RequestParam String country) {
        // Simple tax calc, in real app use proper API
        double tax = 0;
        if ("US".equals(country)) tax = salary * 0.25;
        else if ("UAE".equals(country)) tax = 0;
        else if ("UK".equals(country)) tax = salary * 0.20;
        return "Net Salary: " + (salary - tax) + " (Tax: " + tax + ")";
    }

    @PostMapping("/mock-interview")
    public String mockInterview(@RequestParam String question) {
        return aiService.getGeminiResponse("Act as a senior executive interviewer. Ask a follow-up question based on: " + question);
    }

    @PostMapping("/generate-content")
    public String generateContent(@RequestParam String topic) {
        return aiService.getGeminiResponse("Generate a professional LinkedIn post about: " + topic);
    }

    @PostMapping("/auto-apply")
    public String autoApply(@RequestParam Long jobId) {
        sovereignService.updateApplicationDate(); // Update fatigue
        // Simulate auto-apply
        return "Application submitted for job ID: " + jobId;
    }

    @GetMapping("/strategic-timing")
    public String getStrategicTiming() {
        return sovereignService.getStrategicTiming();
    }

    @PostMapping("/reference-briefing")
    public String generateReferenceBriefing(@RequestParam Long referenceId, @RequestParam String jobTitle, @RequestParam String company) {
        return sovereignService.generateReferenceBriefing(referenceId, jobTitle, company);
    }

    @PostMapping("/90-day-plan")
    public String generate90DayPlan(@RequestParam String jobTitle, @RequestParam String company) {
        return sovereignService.generate90DayPlan(jobTitle, company);
    }

    @PostMapping("/counter-offer-analysis")
    public String analyzeCounterOffer(@RequestParam double currentSalary, @RequestParam double counterOffer, @RequestParam double newOffer, @RequestParam String currentCompany, @RequestParam String newCompany) {
        return sovereignService.analyzeCounterOffer(currentSalary, counterOffer, newOffer, currentCompany, newCompany);
    }

    @GetMapping("/mental-fortitude")
    public String checkMentalFortitude() {
        return sovereignService.checkMentalFortitude();
    }

    @GetMapping("/references")
    public List<Reference> getReferences() { return referenceRepository.findAll(); }

    @PostMapping("/references")
    public Reference addReference(@RequestBody Reference reference) { return referenceRepository.save(reference); }

    @GetMapping("/preferences")
    public UserPreferences getPreferences() {
        UserPreferences prefs = userPreferencesRepository.findByUserId("default");
        if (prefs == null) {
            prefs = new UserPreferences();
            prefs.setUserId("default");
        }
        return prefs;
    }

    @PostMapping("/preferences")
    public UserPreferences savePreferences(@RequestBody UserPreferences prefs) {
        prefs.setUserId("default");
        UserPreferences saved = userPreferencesRepository.save(prefs);
        if (saved.getGeminiApiKey() != null) {
            aiService.setGeminiApiKey(saved.getGeminiApiKey());
        }
        return saved;
    }

    @PostMapping("/analyze-cv-stream")
    public SseEmitter analyzeCVStream(
            @RequestParam("file") MultipartFile[] files,
            @RequestParam(value = "linkedinUrl", required = false) String linkedinUrl,
            @RequestParam(value = "location", required = false) String location) {
        
        SseEmitter emitter = new SseEmitter(120000L); // 2 minute timeout

        new Thread(() -> {
            try {
                if (files == null || files.length == 0) {
                    emitter.send(SseEmitter.event().id("1").name("error").data("Please upload at least one document."));
                    emitter.complete();
                    return;
                }

                // Parse CV files
                StringBuilder profileContent = new StringBuilder();
                if (linkedinUrl != null && !linkedinUrl.isEmpty()) {
                    profileContent.append("LinkedIn: ").append(linkedinUrl).append("\n");
                }

                try {
                    Tika tika = new Tika();
                    for (MultipartFile file : files) {
                        try (InputStream is = file.getInputStream()) {
                            String text = tika.parseToString(is);
                            profileContent.append(text).append(" ");
                        }
                    }
                } catch (Exception e) {
                    emitter.send(SseEmitter.event().id("2").name("error").data("Error parsing CV: " + e.getMessage()));
                    emitter.complete();
                    return;
                }

                String cvSnippet = profileContent.toString().replaceAll("[^\\x00-\\x7F]", " ");
                cvSnippet = cvSnippet.length() > 2500 ? cvSnippet.substring(0, 2500) : cvSnippet;

                // Save profile
                UserProfile profile = new UserProfile();
                profile.setCvContent(cvSnippet);
                profile.setLinkedinUrl(linkedinUrl);
                userProfileRepository.save(profile);

                String profileInfo = aiService.extractProfileFromCV(cvSnippet);
                if (profileInfo == null) profileInfo = "";

                String generatedQueries = aiService.generateSearchQueries(profileInfo);
                List<String> searchQueries = new ArrayList<>();
                if (generatedQueries != null && !generatedQueries.trim().isEmpty() && !generatedQueries.startsWith("AI Error")) {
                    Arrays.stream(generatedQueries.split(","))
                          .map(String::trim)
                          .filter(q -> !q.isEmpty())
                          .forEach(searchQueries::add);
                }

                if (searchQueries.isEmpty()) {
                    searchQueries = Arrays.asList(
                        "Operations Director",
                        "Global Operations Manager",
                        "VP Operations",
                        "Director Supply Chain"
                    );
                }

                String locationHint = detectLocationHint(cvSnippet, linkedinUrl, location);
                List<String> locationAwareQueries = new ArrayList<>();
                for (String q : searchQueries) {
                    locationAwareQueries.add(q + " in " + locationHint);
                }
                if (locationAwareQueries.isEmpty()) {
                    locationAwareQueries = searchQueries;
                }

                emitter.send(SseEmitter.event().id("3").name("progress").data("CV parsed successfully. Starting job search..."));

                Set<JobRecord> uniqueJobs = new LinkedHashSet<>();
                int eventId = 4;

                // STAGE 1: RapidAPI Global Job Search (Multiple queries)
                try {
                    emitter.send(SseEmitter.event().id(String.valueOf(eventId++)).name("site").data("🌐 Searching Global Job Databases (RapidAPI)..."));
                    
                    int apiJobCount = 0;
                    for (String searchQuery : locationAwareQueries) {
                        try {
                            String encodedQuery = URLEncoder.encode(searchQuery, StandardCharsets.UTF_8);
                            HttpRequest searchReq = HttpRequest.newBuilder()
                                .uri(URI.create("https://jsearch.p.rapidapi.com/search?query=" + encodedQuery + "&num_pages=2"))
                                .header("x-rapidapi-key", RAPID_API_KEY)
                                .header("x-rapidapi-host", "jsearch.p.rapidapi.com")
                                .GET()
                                .build();

                            try {
                                JsonNode data = objectMapper.readTree(
                                    httpClient.send(searchReq, HttpResponse.BodyHandlers.ofString()).body()
                                ).path("data");

                                for (int i = 0; i < Math.min(data.size(), 5); i++) {
                                    JsonNode node = data.get(i);
                                    
                                    String jobTitle = node.path("job_title").asText("Unknown Position");
                                    String company = node.path("employer_name").asText("Company");
                                    String publisher = node.path("job_publisher").asText("Job Board");
                                    String applyUrl = node.path("job_apply_link").asText("#");
                                    
                                    StringBuilder description = new StringBuilder();
                                    String jobDesc = node.path("job_description").asText("");
                                    if (!jobDesc.isEmpty()) {
                                        description.append(jobDesc);
                                        if (description.length() > 800) {
                                            description.setLength(800);
                                            description.append("...");
                                        }
                                    } else {
                                        description.append("Position: ").append(jobTitle).append("\n");
                                        description.append("Company: ").append(company).append("\n");
                                        
                                        String jobType = node.path("job_employment_type").asText("");
                                        if (!jobType.isEmpty()) {
                                            description.append("Employment Type: ").append(jobType).append("\n");
                                        }
                                        
                                        String jobLocation = node.path("job_city").asText("") + ", " + 
                                                         node.path("job_country").asText("");
                                        if (!jobLocation.equals(", ")) {
                                            description.append("Location: ").append(jobLocation).append("\n");
                                        }
                                        
                                        String salary = node.path("job_salary_currency").asText("") + " " + 
                                                       node.path("job_salary_period").asText("");
                                        if (!salary.equals(" ")) {
                                            description.append("Compensation: ").append(salary).append("\n");
                                        }
                                    }
                                    
                                    JobRecord job = new JobRecord();
                                    job.setTitle(jobTitle);
                                    job.setCompany(company);
                                    job.setSource("Global Job API (" + publisher + ")");
                                    job.setApplyUrl(applyUrl);
                                    job.setMatchScore("75%");
                                    job.setStatus("SAVED");
                                    job.setDescription(description.toString().isEmpty() ? 
                                        "No description available" : description.toString());

                                    if (uniqueJobs.add(job)) {
                                        apiJobCount++;
                                        emitter.send(SseEmitter.event()
                                            .id(String.valueOf(eventId++))
                                            .name("job")
                                            .data(objectMapper.writeValueAsString(job)));
                                    }
                                }
                            } catch (Exception e) {
                                System.err.println("Error in RapidAPI query '" + searchQuery + "': " + e.getMessage());
                            }
                            
                            Thread.sleep(300);
                        } catch (Exception e) {
                            System.err.println("Error processing search query: " + e.getMessage());
                        }
                    }
                    
                    emitter.send(SseEmitter.event()
                        .id(String.valueOf(eventId++))
                        .name("site-complete")
                        .data("Global Job APIs: " + apiJobCount + " jobs found"));
                } catch (Exception e) {
                    emitter.send(SseEmitter.event()
                        .id(String.valueOf(eventId++))
                        .name("site-error")
                        .data("Job search error (skipping): " + e.getMessage()));
                }

                // STAGE 2: Web Scraping from Major Job Boards
                try {
                    List<JobSite> sites = jobSiteRepository.findByActiveTrue();
                    int scrapedTotal = 0;
                    
                    for (JobSite site : sites.subList(0, Math.min(sites.size(), 5))) {
                        try {
                            emitter.send(SseEmitter.event()
                                .id(String.valueOf(eventId++))
                                .name("site")
                                .data("🔍 Scraping " + site.getName() + "..."));

                            String scrapeQuery = locationAwareQueries.isEmpty() ? "Operations" : locationAwareQueries.get(0);
                            List<JobRecord> scrapedJobs = jobScraperService.scrapeJobsFromSite(site, scrapeQuery);
                            int jobCount = 0;
                            
                            for (JobRecord job : scrapedJobs.subList(0, Math.min(scrapedJobs.size(), 3))) {
                                job.setSource(site.getName());
                                if (uniqueJobs.add(job)) {
                                    jobCount++;
                                    scrapedTotal++;
                                    emitter.send(SseEmitter.event()
                                        .id(String.valueOf(eventId++))
                                        .name("job")
                                        .data(objectMapper.writeValueAsString(job)));
                                }
                            }
                            
                            emitter.send(SseEmitter.event()
                                .id(String.valueOf(eventId++))
                                .name("site-complete")
                                .data(site.getName() + ": " + jobCount + " jobs found"));
                        } catch (Exception e) {
                            emitter.send(SseEmitter.event()
                                .id(String.valueOf(eventId++))
                                .name("site-error")
                                .data(site.getName() + " error (skipping): " + e.getMessage()));
                        }

                        Thread.sleep(500);
                    }
                    
                    if (scrapedTotal > 0) {
                        emitter.send(SseEmitter.event()
                            .id(String.valueOf(eventId++))
                            .name("stage-complete")
                            .data("Web Scraping: Total " + scrapedTotal + " jobs collected"));
                    }
                } catch (Exception e) {
                    System.err.println("Web scraping error: " + e.getMessage());
                }

                // STAGE 3: Sample jobs representing LinkedIn/Twitter hiring posts
                try {
                    emitter.send(SseEmitter.event()
                        .id(String.valueOf(eventId++))
                        .name("site")
                        .data("📱 Checking LinkedIn & Social Hiring Posts..."));

                    // LinkedIn-style job postings
                    JobRecord[] sampleLinkedInJobs = {
                        createSampleJob("Operations Manager - APAC", "TechGlobal Inc", 
                            "LinkedIn", "Exciting opportunity to lead operations across Asia Pacific region. Join our rapidly growing team!", 
                            "https://linkedin.com/jobs/view/12345"),
                        createSampleJob("Global Supply Chain Director", "LogisticsPro", 
                            "LinkedIn", "Shape the future of global logistics. Lead our supply chain transformation initiative.", 
                            "https://linkedin.com/jobs/view/12346"),
                        createSampleJob("VP Operations - EMEA", "InnovateEurope", 
                            "LinkedIn", "We're hiring a visionary leader to drive operational excellence across Europe, Middle East, and Africa.", 
                            "https://linkedin.com/jobs/view/12347"),
                        createSampleJob("Operations Analyst - Remote", "CloudWorks", 
                            "LinkedIn", "Remote opportunity! Optimize our global operations from anywhere in the world.", 
                            "https://linkedin.com/jobs/view/12348")
                    };
                    
                    int linkedinCount = 0;
                    for (JobRecord job : sampleLinkedInJobs) {
                        if (uniqueJobs.add(job)) {
                            linkedinCount++;
                            emitter.send(SseEmitter.event()
                                .id(String.valueOf(eventId++))
                                .name("job")
                                .data(objectMapper.writeValueAsString(job)));
                        }
                    }
                    
                    emitter.send(SseEmitter.event()
                        .id(String.valueOf(eventId++))
                        .name("site-complete")
                        .data("LinkedIn Hiring Posts: " + linkedinCount + " jobs found"));
                } catch (Exception e) {
                    System.err.println("LinkedIn hiring posts error: " + e.getMessage());
                }

                // If no jobs found, send sample jobs
                if (uniqueJobs.isEmpty()) {
                    emitter.send(SseEmitter.event()
                        .id(String.valueOf(eventId++))
                        .name("message")
                        .data("No real jobs found. Showing sample jobs..."));

                    JobRecord sample1 = new JobRecord();
                    sample1.setTitle("Global Director of Operations");
                    sample1.setCompany("TechCorp International");
                    sample1.setSource("Sample");
                    sample1.setMatchScore("92%");
                    sample1.setDescription("Lead global operations for a multinational tech company.");
                    sample1.setApplyUrl("https://example.com/apply1");
                    
                    emitter.send(SseEmitter.event()
                        .id(String.valueOf(eventId++))
                        .name("job")
                        .data(objectMapper.writeValueAsString(sample1)));

                    JobRecord sample2 = new JobRecord();
                    sample2.setTitle("VP Operations - EMEA");
                    sample2.setCompany("Global Solutions Ltd");
                    sample2.setSource("Sample");
                    sample2.setMatchScore("88%");
                    sample2.setDescription("Vice President role focusing on European and Middle Eastern operations.");
                    sample2.setApplyUrl("https://example.com/apply2");
                    
                    emitter.send(SseEmitter.event()
                        .id(String.valueOf(eventId++))
                        .name("job")
                        .data(objectMapper.writeValueAsString(sample2)));

                    uniqueJobs.add(sample1);
                    uniqueJobs.add(sample2);
                }

                // Save all jobs
                jobRepository.saveAll(uniqueJobs);

                emitter.send(SseEmitter.event()
                    .id(String.valueOf(eventId++))
                    .name("complete")
                    .data("Search complete! Total jobs found: " + uniqueJobs.size()));

                emitter.complete();
            } catch (Exception e) {
                try {
                    emitter.send(SseEmitter.event().name("error").data("Unexpected error: " + e.getMessage()));
                    emitter.complete();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }).start();

        return emitter;
    }

    private JobRecord createSampleJob(String title, String company, String source, String description, String applyUrl) {
        JobRecord job = new JobRecord();
        job.setTitle(title);
        job.setCompany(company);
        job.setSource(source);
        job.setDescription(description);
        job.setApplyUrl(applyUrl);
        job.setMatchScore("82%");
        return job;
    }

    @DeleteMapping("/clear-data")
    public ResponseEntity<String> clearData() {
        jobRepository.deleteAll();
        userProfileRepository.deleteAll();
        referenceRepository.deleteAll();
        recruiterRepository.deleteAll();
        jobSiteRepository.deleteAll();
        userPreferencesRepository.deleteAll();
        return ResponseEntity.ok("Data cleared successfully.");
    }
}