package com.example.demo;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.*;

@Service
public class JobScraperService {

    @Autowired private JobSiteRepository jobSiteRepository;

    public List<JobRecord> scrapeJobs(String query) {
        List<JobRecord> jobs = new ArrayList<>();
        List<JobSite> sites = jobSiteRepository.findByActiveTrue();

        for (JobSite site : sites) {
            try {
                String searchUrl = buildSearchUrl(site.getUrl(), query);
                Document doc = Jsoup.connect(searchUrl).userAgent("Mozilla/5.0").timeout(10000).get();
                Elements jobElements = extractJobElements(doc, site.getName());

                for (Element el : jobElements) {
                    JobRecord job = new JobRecord();
                    job.setTitle(extractTitle(el));
                    job.setCompany(extractCompany(el));
                    job.setSource(site.getName());
                    job.setApplyUrl(extractApplyUrl(el));
                    job.setDescription(extractDescription(el));
                    job.setMatchScore("Pending"); // Will be set by matching engine
                    jobs.add(job);
                }
            } catch (IOException e) {
                // Log error
            }
        }
        return jobs;
    }

    public List<JobRecord> scrapeJobsFromSite(JobSite site, String query) {
        List<JobRecord> jobs = new ArrayList<>();
        try {
            String searchUrl = buildSearchUrl(site.getUrl(), query);
            Document doc = Jsoup.connect(searchUrl).userAgent("Mozilla/5.0").timeout(10000).get();
            Elements jobElements = extractJobElements(doc, site.getName());

            for (Element el : jobElements) {
                JobRecord job = new JobRecord();
                job.setTitle(extractTitle(el));
                job.setCompany(extractCompany(el));
                job.setSource(site.getName());
                job.setApplyUrl(extractApplyUrl(el));
                job.setDescription(extractDescription(el));
                job.setMatchScore("Pending");
                jobs.add(job);
            }
        } catch (Exception e) {
            System.err.println("Error scraping " + site.getName() + ": " + e.getMessage());
        }
        return jobs;
    }

    private String buildSearchUrl(String baseUrl, String query) {
        String[] qAndLoc = splitQueryLocation(query);
        String role = qAndLoc[0];
        String loc = qAndLoc[1];

        // Customize based on site
        if (baseUrl.contains("linkedin.com")) {
            String url = baseUrl;
            if (!url.endsWith("/")) url += "/";
            url += "jobs/search/?keywords=" + role.replace(" ", "%20");
            if (!loc.isEmpty()) url += "&location=" + loc.replace(" ", "%20");
            return url;
        } else if (baseUrl.contains("indeed.com")) {
            String url = baseUrl;
            if (!url.endsWith("/")) url += "/";
            url += "jobs?q=" + role.replace(" ", "+");
            if (!loc.isEmpty()) url += "&l=" + loc.replace(" ", "+");
            return url;
        } else if (baseUrl.contains("naukri.com")) {
            if (!loc.isEmpty()) {
                return "https://www.naukri.com/" + role.replace(" ", "-").toLowerCase() + "-jobs-in-" + loc.replace(" ", "-").toLowerCase();
            }
            return "https://www.naukri.com/" + role.replace(" ", "-").toLowerCase() + "-jobs";
        } else if (baseUrl.contains("glassdoor.com")) {
            return baseUrl + "/Job/jobs.htm?sc.keyword=" + role.replace(" ", "%20");
        }
        // Add more sites
        return baseUrl + "?q=" + query.replace(" ", "+");
    }

    private String[] splitQueryLocation(String query) {
        if (query == null) {
            return new String[] {"", ""};
        }
        String cleaned = query.trim();
        if (cleaned.toLowerCase().contains(" in ")) {
            int idx = cleaned.toLowerCase().lastIndexOf(" in ");
            String role = cleaned.substring(0, idx).trim();
            String loc = cleaned.substring(idx + 4).trim();
            return new String[] {role, loc};
        }
        return new String[] {cleaned, ""};
    }

    private Elements extractJobElements(Document doc, String siteName) {
        // Site-specific selectors - updated for current sites
        if (siteName.contains("LinkedIn")) {
            return doc.select(".job-search-card, .job-card-container, [data-job-id]");
        } else if (siteName.contains("Indeed")) {
            return doc.select(".job_seen_beacon, .jobsearch-SerpJobCard, .jobCard");
        } else if (siteName.contains("Glassdoor")) {
            return doc.select(".react-job-listing, .jobContainer, .jobListing");
        } else if (siteName.contains("Monster")) {
            return doc.select(".job-card, .card-job");
        } else if (siteName.contains("CareerBuilder")) {
            return doc.select(".job-listing, .job-item");
        }
        return doc.select(".job, .vacancy, .position, .job-card, .job-listing"); // Generic
    }

    private String extractTitle(Element el) {
        Element titleEl = el.selectFirst("h3, .jobtitle, .title, a[data-job-title], .jobTitle, .job-title");
        return titleEl != null ? titleEl.text().trim() : "Unknown Title";
    }

    private String extractCompany(Element el) {
        Element compEl = el.selectFirst(".company, .employer, [data-company-name], .companyName, .company-name");
        return compEl != null ? compEl.text().trim() : "Unknown Company";
    }

    private String extractApplyUrl(Element el) {
        Element linkEl = el.selectFirst("a[href]");
        if (linkEl != null) {
            String href = linkEl.attr("href");
            if (href.startsWith("/")) {
                // Relative URL, need to make absolute
                // But since we don't have base, return as is or #
                return "#";
            }
            return href;
        }
        return "#";
    }

    private String extractDescription(Element el) {
        Element descEl = el.selectFirst(".description, .summary, .job-description, .jobSnippet, .job-snippet");
        return descEl != null ? descEl.text().trim() : "No description available";
    }
}