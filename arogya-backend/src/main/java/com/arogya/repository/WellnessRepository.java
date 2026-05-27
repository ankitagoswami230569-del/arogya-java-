package com.arogya.repository;

import com.arogya.entity.Wellness;
import com.arogya.entity.enums.WellnessCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WellnessRepository extends JpaRepository<Wellness, Long> {

    List<Wellness> findByCategory(WellnessCategory category);

    List<Wellness> findAllByOrderByCreatedAtDesc();
}
