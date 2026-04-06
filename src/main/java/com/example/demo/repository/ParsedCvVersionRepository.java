package com.example.demo.repository;

import com.example.demo.model.ParsedCvVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ParsedCvVersionRepository extends JpaRepository<ParsedCvVersion, Long> {
    List<ParsedCvVersion> findByProfileId(Long profileId);
    ParsedCvVersion findByProfileIdAndIsBaseCvTrue(Long profileId);
}
