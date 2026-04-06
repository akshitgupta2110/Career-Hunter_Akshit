package com.example.demo.repository;

import com.example.demo.model.RoleMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RoleMatchRepository extends JpaRepository<RoleMatch, Long> {
    List<RoleMatch> findByProfileId(Long profileId);
}
