package com.arogya.repository;

import com.arogya.entity.Assessment;
import com.arogya.entity.enums.TestType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssessmentRepository extends JpaRepository<Assessment, Long> {

    List<Assessment> findByUserId(Long userId);

    List<Assessment> findByUserIdOrderBySubmittedAtDesc(Long userId);

    List<Assessment> findByUserIdAndTestType(Long userId, TestType testType);
}
