package com.arogya.controller;

import com.arogya.dto.MoodRequest;
import com.arogya.dto.MoodResponse;
import com.arogya.entity.enums.MoodType;
import com.arogya.service.MoodService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * MockMvc tests for MoodController.
 */
@WebMvcTest(MoodController.class)
@Import(com.arogya.security.config.SecurityConfig.class)
class MoodControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean MoodService moodService;
    @MockBean com.arogya.security.jwt.JwtAuthFilter jwtAuthFilter;
    @MockBean com.arogya.security.config.CustomUserDetailsService userDetailsService;
    @MockBean org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    @MockBean org.springframework.security.authentication.AuthenticationManager authenticationManager;

    private MoodResponse buildMoodResponse() {
        return MoodResponse.builder()
                .id(1L).mood(MoodType.HAPPY)
                .note("Feeling good").stressLevel(3)
                .date(LocalDate.now()).userId(1L).userName("Test User")
                .build();
    }

    @Test
    @WithMockUser(username = "test@example.com", roles = "USER")
    @DisplayName("POST /mood/add — 201 Created with valid mood")
    void addMood_valid_returns201() throws Exception {
        MoodRequest req = new MoodRequest();
        req.setMood(MoodType.HAPPY);
        req.setStressLevel(3);
        req.setDate(LocalDate.now());

        when(moodService.addMood(any(MoodRequest.class), anyString()))
                .thenReturn(buildMoodResponse());

        mockMvc.perform(post("/mood/add")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mood").value("HAPPY"))
                .andExpect(jsonPath("$.stressLevel").value(3));
    }

    @Test
    @WithMockUser(username = "test@example.com", roles = "USER")
    @DisplayName("POST /mood/add — 400 when stressLevel out of range")
    void addMood_invalidStress_returns400() throws Exception {
        MoodRequest req = new MoodRequest();
        req.setMood(MoodType.HAPPY);
        req.setStressLevel(15); // max is 10

        mockMvc.perform(post("/mood/add")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "test@example.com", roles = "USER")
    @DisplayName("GET /mood/history — 200 OK returns list")
    void getMoodHistory_returns200() throws Exception {
        when(moodService.getMoodHistory(anyString()))
                .thenReturn(List.of(buildMoodResponse()));

        mockMvc.perform(get("/mood/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].mood").value("HAPPY"));
    }

    @Test
    @WithMockUser(username = "test@example.com", roles = "USER")
    @DisplayName("GET /mood/analytics — 200 OK returns analytics map")
    void getMoodAnalytics_returns200() throws Exception {
        when(moodService.getMoodAnalytics(anyString()))
                .thenReturn(Map.of(
                        "averageStressLevel", 4.5,
                        "totalEntries", 10,
                        "stressInterpretation", "Moderate Stress",
                        "moodDistribution", Map.of("HAPPY", 5L)
                ));

        mockMvc.perform(get("/mood/analytics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEntries").value(10));
    }

    @Test
    @DisplayName("GET /mood/history — 401 Unauthorized without token")
    void getMoodHistory_noAuth_returns401() throws Exception {
        mockMvc.perform(get("/mood/history"))
                .andExpect(status().isUnauthorized());
    }
}
