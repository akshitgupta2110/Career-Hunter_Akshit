package com.example.demo.repository;

import com.example.demo.model.JobListing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface JobListingRepository extends JpaRepository<JobListing, Long> {
    List<JobListing> findByJobCountryAndJobLocation(String country, String location);
    List<JobListing> findByCompanyName(String companyName);
    JobListing findByExternalJobIdAndSource(String jobId, String source);
}
