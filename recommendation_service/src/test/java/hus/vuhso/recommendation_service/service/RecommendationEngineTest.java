package hus.vuhso.recommendation_service.service;

import hus.vuhso.recommendation_service.entity.UserEventInteraction;
import hus.vuhso.recommendation_service.repository.UserEventInteractionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RecommendationEngine")
class RecommendationEngineTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private UserEventInteractionRepository interactionRepository;

    @Mock
    private ValueOperations<String, String> valueOps;

    @InjectMocks
    private RecommendationEngine recommendationEngine;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOps);
    }

    @Nested
    @DisplayName("Cache layer")
    class CacheLayer {

        @Test
        @DisplayName("should return cached recommendations on cache hit")
        void cacheHit() {
            when(valueOps.get("rec:user:1")).thenReturn("4,5,6");

            List<Long> result = recommendationEngine.getRecommendations(1L, 5);

            assertThat(result).containsExactly(4L, 5L, 6L);
            verify(valueOps, never()).set(anyString(), anyString(), any());
        }

        @Test
        @DisplayName("should compute and cache when cache miss after matrix refresh")
        void cacheMissAfterMatrixRefresh() {
            when(valueOps.get("rec:user:1")).thenReturn(null);

            // User 1 booked events 1, 2; User 2 booked events 1, 2, 4
            // They share 2 events (1, 2) → meets MIN_COMMON_EVENTS=2
            // User 2 has event 4 not booked by User 1 → recommend event 4
            UserEventInteraction i1 = UserEventInteraction.builder()
                    .userId(1L).eventId(1L).interactionType("BOOKING").score(1.0).build();
            UserEventInteraction i2 = UserEventInteraction.builder()
                    .userId(1L).eventId(2L).interactionType("BOOKING").score(1.0).build();
            UserEventInteraction i3 = UserEventInteraction.builder()
                    .userId(2L).eventId(1L).interactionType("BOOKING").score(1.0).build();
            UserEventInteraction i4 = UserEventInteraction.builder()
                    .userId(2L).eventId(2L).interactionType("BOOKING").score(1.0).build();
            UserEventInteraction i5 = UserEventInteraction.builder()
                    .userId(2L).eventId(4L).interactionType("BOOKING").score(1.0).build();

            when(interactionRepository.findAll()).thenReturn(List.of(i1, i2, i3, i4, i5));
            recommendationEngine.refreshMatrix();

            List<Long> result = recommendationEngine.getRecommendations(1L, 5);

            assertThat(result).isNotEmpty();
            assertThat(result).contains(4L);
            assertThat(result).doesNotContain(1L, 2L);
            verify(valueOps).set(eq("rec:user:1"), anyString(), any());
        }

        @Test
        @DisplayName("should return empty list when matrix is empty")
        void emptyMatrix() {
            when(valueOps.get("rec:user:1")).thenReturn(null);
            when(interactionRepository.findAll()).thenReturn(Collections.emptyList());
            recommendationEngine.refreshMatrix();

            List<Long> result = recommendationEngine.getRecommendations(1L, 5);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Cache invalidation")
    class CacheInvalidation {

        @Test
        @DisplayName("should delete Redis key for user")
        void invalidateCache() {
            recommendationEngine.invalidateCache(1L);

            verify(redisTemplate).delete("rec:user:1");
        }
    }

    @Nested
    @DisplayName("Matrix refresh")
    class MatrixRefresh {

        @Test
        @DisplayName("should load interactions from DB and populate matrix")
        void refreshMatrixLoadsFromDB() {
            UserEventInteraction i1 = UserEventInteraction.builder()
                    .userId(1L).eventId(1L).interactionType("BOOKING").score(1.0).build();
            UserEventInteraction i2 = UserEventInteraction.builder()
                    .userId(1L).eventId(2L).interactionType("BOOKING").score(1.0).build();
            UserEventInteraction i3 = UserEventInteraction.builder()
                    .userId(2L).eventId(3L).interactionType("BOOKING").score(1.0).build();

            when(interactionRepository.findAll()).thenReturn(List.of(i1, i2, i3));

            recommendationEngine.refreshMatrix();

            verify(interactionRepository).findAll();

            // After refresh, getRecommendations should use cached data
            // User 1 (events 1,2) and User 2 (event 3) share no events (< 2 common)
            // so no similar users → empty result
            when(valueOps.get("rec:user:1")).thenReturn(null);
            List<Long> result = recommendationEngine.getRecommendations(1L, 5);
            assertThat(result).isEmpty();
        }
    }
}
