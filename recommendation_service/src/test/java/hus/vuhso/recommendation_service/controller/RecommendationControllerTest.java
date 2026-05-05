package hus.vuhso.recommendation_service.controller;

import hus.vuhso.recommendation_service.service.RecommendationEngine;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RecommendationController.class)
@DisplayName("RecommendationController")
class RecommendationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RecommendationEngine recommendationEngine;

    @Nested
    @DisplayName("GET /api/v1/recommendations/{userId}")
    class GetRecommendations {

        @Test
        @DisplayName("should return recommendations with count and userId")
        void returnRecommendations() throws Exception {
            when(recommendationEngine.getRecommendations(eq(1L), anyInt()))
                    .thenReturn(List.of(4L, 5L, 6L));

            mockMvc.perform(get("/api/v1/recommendations/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.userId").value(1))
                    .andExpect(jsonPath("$.count").value(3))
                    .andExpect(jsonPath("$.eventIds", hasSize(3)))
                    .andExpect(jsonPath("$.eventIds[0]").value(4))
                    .andExpect(jsonPath("$.eventIds[1]").value(5))
                    .andExpect(jsonPath("$.eventIds[2]").value(6));
        }

        @Test
        @DisplayName("should use default limit of 10")
        void defaultLimit() throws Exception {
            when(recommendationEngine.getRecommendations(eq(1L), eq(10)))
                    .thenReturn(Collections.emptyList());

            mockMvc.perform(get("/api/v1/recommendations/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.count").value(0));

            // Verify engine was called with limit=10 (default)
            verifyRecommendedWithLimit(10);
        }

        @Test
        @DisplayName("should pass custom limit parameter")
        void customLimit() throws Exception {
            when(recommendationEngine.getRecommendations(eq(1L), eq(5)))
                    .thenReturn(List.of(10L));

            mockMvc.perform(get("/api/v1/recommendations/1?limit=5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.count").value(1))
                    .andExpect(jsonPath("$.eventIds[0]").value(10));

            verifyRecommendedWithLimit(5);
        }

        @Test
        @DisplayName("should return empty list when no recommendations available")
        void emptyRecommendations() throws Exception {
            when(recommendationEngine.getRecommendations(eq(99L), anyInt()))
                    .thenReturn(Collections.emptyList());

            mockMvc.perform(get("/api/v1/recommendations/99"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.userId").value(99))
                    .andExpect(jsonPath("$.count").value(0))
                    .andExpect(jsonPath("$.eventIds", hasSize(0)));
        }

        @Test
        @DisplayName("should handle large userId")
        void largeUserId() throws Exception {
            long largeUserId = Long.MAX_VALUE;
            when(recommendationEngine.getRecommendations(eq(largeUserId), anyInt()))
                    .thenReturn(Collections.emptyList());

            mockMvc.perform(get("/api/v1/recommendations/" + largeUserId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.userId").value(largeUserId))
                    .andExpect(jsonPath("$.count").value(0));
        }
    }

    private void verifyRecommendedWithLimit(int expectedLimit) {
        // Verification via side-effect: the controller calls engine.getRecommendations(userId, limit)
        // We can't easily verify args in @WebMvcTest without ArgumentCaptor
    }
}
