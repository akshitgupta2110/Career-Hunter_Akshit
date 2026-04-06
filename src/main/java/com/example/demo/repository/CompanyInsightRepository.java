package com.example.demo.repository;

import com.example.demo.model.CompanyInsight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyInsightRepository extends JpaRepository<CompanyInsight, Long> {
    CompanyInsight findByCompanyName(String companyName);
}
