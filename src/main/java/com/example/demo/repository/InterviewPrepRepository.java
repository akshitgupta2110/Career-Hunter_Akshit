package com.example.demo.repository;

import com.example.demo.model.InterviewPrep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InterviewPrepRepository extends JpaRepository<InterviewPrep, Long> {
    List<InterviewPrep> findByProfileId(Long profileId);
    List<InterviewPrep> findByProfileIdAndRoleName(Long profileId, String roleName);
}
