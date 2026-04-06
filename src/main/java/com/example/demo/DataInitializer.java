package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private JobSiteRepository jobSiteRepository;

    @Override
    public void run(String... args) throws Exception {
        if (jobSiteRepository.count() == 0) {
            // Populate with the provided list
            jobSiteRepository.save(new JobSite("LinkedIn Jobs", "https://www.linkedin.com/jobs/", "Job Board"));
            jobSiteRepository.save(new JobSite("Indeed Worldwide", "https://www.indeed.com/worldwide", "Job Board"));
            jobSiteRepository.save(new JobSite("Google for Jobs", "https://www.google.com/search?q=jobs", "Aggregator"));
            jobSiteRepository.save(new JobSite("Glassdoor", "https://www.glassdoor.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Monster", "https://www.monster.com", "Job Board"));
            jobSiteRepository.save(new JobSite("CareerBuilder", "https://www.careerbuilder.com", "Job Board"));
            jobSiteRepository.save(new JobSite("SimplyHired", "https://www.simplyhired.com", "Aggregator"));
            jobSiteRepository.save(new JobSite("ZipRecruiter", "https://www.ziprecruiter.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Jooble", "https://jooble.org", "Aggregator"));
            jobSiteRepository.save(new JobSite("Recruit.net", "https://www.recruit.net", "Aggregator"));
            jobSiteRepository.save(new JobSite("JobisJob", "https://www.jobisjob.com", "Aggregator"));
            jobSiteRepository.save(new JobSite("OverseasJobs", "https://www.overseasjobs.com", "Job Board"));
            jobSiteRepository.save(new JobSite("InternationalJobs", "https://www.internationaljobs.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Idealist", "https://www.idealist.org", "Niche Board"));
            jobSiteRepository.save(new JobSite("Devex", "https://www.devex.com/jobs", "Niche Board"));
            jobSiteRepository.save(new JobSite("Impactpool", "https://www.impactpool.org", "Niche Board"));
            jobSiteRepository.save(new JobSite("FlexJobs", "https://www.flexjobs.com", "Niche Board"));
            jobSiteRepository.save(new JobSite("AngelList Talent (Wellfound)", "https://wellfound.com/jobs", "Niche Board"));
            jobSiteRepository.save(new JobSite("Jobboard Finder", "https://www.jobboardfinder.com/en/", "Directory"));
            jobSiteRepository.save(new JobSite("Relocate.me", "https://relocate.me", "Niche Board"));
            jobSiteRepository.save(new JobSite("Naukri", "https://www.naukri.com", "Job Board"));
            jobSiteRepository.save(new JobSite("TimesJobs", "https://www.timesjobs.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Shine", "https://www.shine.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Foundit India (Monster)", "https://www.foundit.in", "Job Board"));
            jobSiteRepository.save(new JobSite("Indeed India", "https://in.indeed.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Freshersworld", "https://www.freshersworld.com", "Job Board"));
            jobSiteRepository.save(new JobSite("PlacementIndia", "https://www.placementindia.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Bdjobs", "https://www.bdjobs.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Mustakbil", "https://www.mustakbil.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Rozee.pk", "https://www.rozee.pk", "Job Board"));
            jobSiteRepository.save(new JobSite("Merojob", "https://merojob.com", "Job Board"));
            jobSiteRepository.save(new JobSite("JobStreet", "https://www.jobstreet.com", "Job Board"));
            jobSiteRepository.save(new JobSite("JobsDB", "https://www.jobsdb.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Kalibrr", "https://www.kalibrr.com", "Job Board"));
            jobSiteRepository.save(new JobSite("VietnamWorks", "https://www.vietnamworks.com", "Job Board"));
            jobSiteRepository.save(new JobSite("MyCareersFuture", "https://www.mycareersfuture.gov.sg", "Job Board"));
            jobSiteRepository.save(new JobSite("JobsCentral", "https://jobscentral.com.sg", "Job Board"));
            jobSiteRepository.save(new JobSite("51job", "https://www.51job.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Zhaopin", "https://www.zhaopin.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Liepin", "https://www.liepin.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Daijob", "https://www.daijob.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Rikunabi Nexthttps", "https://next.rikunabi.com", "Job Board"));
            jobSiteRepository.save(new JobSite("JobKorea", "https://www.jobkorea.co.kr", "Job Board"));
            jobSiteRepository.save(new JobSite("Saramin", "https://www.saramin.co.kr", "Job Board"));
            jobSiteRepository.save(new JobSite("SEEK", "https://www.seek.com.au", "Job Board"));
            jobSiteRepository.save(new JobSite("Jora", "https://au.jora.com", "Aggregator"));
            jobSiteRepository.save(new JobSite("CareerOne", "https://www.careerone.com.au", "Job Board"));
            jobSiteRepository.save(new JobSite("Trade Me Jobs", "https://www.trademe.co.nz/jobs", "Job Board"));
            jobSiteRepository.save(new JobSite("Bayt", "https://www.bayt.com", "Job Board"));
            jobSiteRepository.save(new JobSite("GulfTalent", "https://www.gulftalent.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Naukrigulf", "https://www.naukrigulf.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Monster Gulf", "https://www.monstergulf.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Careers24", "https://www.careers24.com", "Job Board"));
            jobSiteRepository.save(new JobSite("PNet", "https://www.pnet.co.za", "Job Board"));
            jobSiteRepository.save(new JobSite("Reed", "https://www.reed.co.uk", "Job Board"));
            jobSiteRepository.save(new JobSite("Totaljobs", "https://www.totaljobs.com", "Job Board"));
            jobSiteRepository.save(new JobSite("CV-Library", "https://www.cv-library.co.uk", "Job Board"));
            jobSiteRepository.save(new JobSite("Adzuna", "https://www.adzuna.co.uk", "Aggregator"));
            jobSiteRepository.save(new JobSite("StepStone", "https://www.stepstone.de", "Job Board"));
            jobSiteRepository.save(new JobSite("XING Jobs", "https://www.xing.com/jobs", "Job Board"));
            jobSiteRepository.save(new JobSite("Jobindex", "https://www.jobindex.dk", "Job Board"));
            jobSiteRepository.save(new JobSite("EURES", "https://ec.europa.eu/eures", "Job Board"));
            jobSiteRepository.save(new JobSite("Indeed US", "https://www.indeed.com", "Job Board"));
            jobSiteRepository.save(new JobSite("LinkedIn Jobs US", "https://www.linkedin.com/jobs", "Job Board"));
            jobSiteRepository.save(new JobSite("Glassdoor US", "https://www.glassdoor.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Monster US", "https://www.monster.com", "Job Board"));
            jobSiteRepository.save(new JobSite("CareerBuilder US", "https://www.careerbuilder.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Dice", "https://www.dice.com", "Niche Board"));
            jobSiteRepository.save(new JobSite("Indeed Canada", "https://ca.indeed.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Job Bank Canada", "https://www.jobbank.gc.ca", "Job Board"));
            jobSiteRepository.save(new JobSite("Computrabajo", "https://www.computrabajo.com", "Job Board"));
            jobSiteRepository.save(new JobSite("Bumeran", "https://www.bumeran.com.ar", "Job Board"));
            jobSiteRepository.save(new JobSite("Catho", "https://www.catho.com.br", "Job Board"));
            jobSiteRepository.save(new JobSite("Vagas", "https://www.vagas.com.br", "Job Board"));
            jobSiteRepository.save(new JobSite("Randstad", "https://www.randstad.com", "Recruitment Agency"));
            jobSiteRepository.save(new JobSite("Adecco", "https://www.adecco.com", "Recruitment Agency"));
            jobSiteRepository.save(new JobSite("ManpowerGroup", "https://www.manpowergroup.com", "Recruitment Agency"));
            jobSiteRepository.save(new JobSite("Korn Ferry", "https://www.kornferry.com/careers", "Executive Search"));
            jobSiteRepository.save(new JobSite("Antal International", "https://www.antal.com", "Recruitment Agency"));
            jobSiteRepository.save(new JobSite("NPAworldwide", "https://www.npaworldwide.com", "Recruitment Network"));
            jobSiteRepository.save(new JobSite("HR International", "https://www.hrinternational.in", "Overseas Manpower Consultant"));
            jobSiteRepository.save(new JobSite("Ambe International", "https://www.ambeinter.com", "Overseas Recruitment Agency"));
            jobSiteRepository.save(new JobSite("The Final Advice", "https://thefinaladvice.in", "Job Consultancy"));
            jobSiteRepository.save(new JobSite("Alliance Recruitment Agency", "https://www.allianceinternational.co.in/international-recruitment-agencies/", "Recruitment Agency"));
        }
    }
}