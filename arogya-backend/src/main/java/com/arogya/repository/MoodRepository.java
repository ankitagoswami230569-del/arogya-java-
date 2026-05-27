package com.arogya.repository;

import com.arogya.entity.Mood;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MoodRepository extends JpaRepository<Mood, Long> {

    List<Mood> findByUserId(Long userId);

    List<Mood> findByUserIdOrderByDateDesc(Long userId);

    List<Mood> findByDate(LocalDate date);

    // Average stress level for a user
    @Query("SELECT AVG(m.stressLevel) FROM Mood m WHERE m.user.id = :userId")
    Double findAverageStressLevelByUserId(Long userId);

    // Count moods by type for a user (for analytics)
    @Query("SELECT m.mood, COUNT(m) FROM Mood m WHERE m.user.id = :userId GROUP BY m.mood")
    List<Object[]> countMoodsByTypeForUser(Long userId);
}
