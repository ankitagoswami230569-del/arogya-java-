package com.arogya.config;

import com.arogya.entity.Wellness;
import com.arogya.entity.enums.WellnessCategory;
import com.arogya.repository.WellnessRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds initial wellness data into the database on startup.
 * Only runs if the wellness table is empty.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final WellnessRepository wellnessRepository;

    @Override
    public void run(String... args) {
        if (wellnessRepository.count() == 0) {
            log.info("Seeding wellness data...");
            wellnessRepository.saveAll(List.of(
                // MEDITATION
                Wellness.builder().title("5-Minute Mindfulness Meditation")
                    .description("Sit comfortably, close your eyes, and focus on your breath. " +
                        "Inhale for 4 counts, hold for 4, exhale for 4. Repeat for 5 minutes. " +
                        "This simple practice reduces anxiety and improves focus.")
                    .category(WellnessCategory.MEDITATION).build(),

                Wellness.builder().title("Body Scan Meditation")
                    .description("Lie down and slowly bring awareness to each part of your body from toes to head. " +
                        "Notice sensations without judgment. This helps release physical tension and promotes relaxation.")
                    .category(WellnessCategory.MEDITATION).build(),

                // BREATHING
                Wellness.builder().title("4-7-8 Breathing Technique")
                    .description("Inhale through your nose for 4 seconds, hold your breath for 7 seconds, " +
                        "then exhale completely through your mouth for 8 seconds. " +
                        "Repeat 4 times. This technique activates the parasympathetic nervous system.")
                    .category(WellnessCategory.BREATHING).build(),

                Wellness.builder().title("Box Breathing")
                    .description("Inhale for 4 counts, hold for 4 counts, exhale for 4 counts, hold for 4 counts. " +
                        "This square breathing pattern is used by Navy SEALs to stay calm under pressure.")
                    .category(WellnessCategory.BREATHING).build(),

                // MOTIVATION
                Wellness.builder().title("Daily Affirmations")
                    .description("Start your day with positive affirmations: 'I am capable', 'I am worthy of love', " +
                        "'I choose peace over worry'. Repeat these 10 times each morning to rewire your mindset.")
                    .category(WellnessCategory.MOTIVATION).build(),

                Wellness.builder().title("Gratitude Journaling")
                    .description("Every evening, write down 3 things you are grateful for. " +
                        "Research shows that gratitude practice significantly improves mental well-being " +
                        "and reduces symptoms of depression.")
                    .category(WellnessCategory.MOTIVATION).build(),

                // SLEEP
                Wellness.builder().title("Sleep Hygiene Tips")
                    .description("Maintain a consistent sleep schedule. Avoid screens 1 hour before bed. " +
                        "Keep your room cool and dark. Avoid caffeine after 2 PM. " +
                        "Good sleep is the foundation of mental health.")
                    .category(WellnessCategory.SLEEP).build(),

                Wellness.builder().title("Progressive Muscle Relaxation for Sleep")
                    .description("Before bed, tense each muscle group for 5 seconds then release. " +
                        "Start from your feet and work up to your face. " +
                        "This technique reduces physical tension and prepares your body for deep sleep.")
                    .category(WellnessCategory.SLEEP).build()
            ));
            log.info("Wellness data seeded successfully.");
        }
    }
}
