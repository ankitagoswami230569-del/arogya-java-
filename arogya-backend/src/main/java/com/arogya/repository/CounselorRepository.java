package com.arogya.repository;

import com.arogya.entity.Counselor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CounselorRepository extends JpaRepository<Counselor, Long> {

    Optional<Counselor> findByUserId(Long userId);

    List<Counselor> findBySpecializationContainingIgnoreCase(String specialization);

    boolean existsByUserId(Long userId);
}
