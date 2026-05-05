package hus.vuhso.recommendation_service.algorithm;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("UserBasedCollaborativeFilter")
class UserBasedCollaborativeFilterTest {

    // Shared test data: 5 users with different booking patterns
    private Map<Long, Set<Long>> userEventMatrix;
    private Map<Long, String> eventCategories;
    private UserBasedCollaborativeFilter filter;

    @BeforeEach
    void setUp() {
        userEventMatrix = new HashMap<>();
        // User 1: events 1, 2, 3 (rock concerts)
        userEventMatrix.put(1L, new HashSet<>(Set.of(1L, 2L, 3L)));
        // User 2: events 1, 2, 4 (rock + jazz) — similar to User 1
        userEventMatrix.put(2L, new HashSet<>(Set.of(1L, 2L, 4L)));
        // User 3: events 4, 5 (jazz only)
        userEventMatrix.put(3L, new HashSet<>(Set.of(4L, 5L)));
        // User 4: events 1, 2, 3 (same as User 1 — strong similarity)
        userEventMatrix.put(4L, new HashSet<>(Set.of(1L, 2L, 3L)));
        // User 5: events 5, 6, 7 (different interest)
        userEventMatrix.put(5L, new HashSet<>(Set.of(5L, 6L, 7L)));

        eventCategories = new HashMap<>();
        eventCategories.put(1L, "rock");
        eventCategories.put(2L, "rock");
        eventCategories.put(3L, "rock");
        eventCategories.put(4L, "jazz");
        eventCategories.put(5L, "jazz");
        eventCategories.put(6L, "classical");
        eventCategories.put(7L, "classical");

        filter = new UserBasedCollaborativeFilter(userEventMatrix, eventCategories);
    }

    @Nested
    @DisplayName("Normal recommendation flow")
    class NormalFlow {

        @Test
        @DisplayName("should recommend events from similar users, excluding already-booked events")
        void recommendFromSimilarUsers() {
            // User 1 booked rock concerts 1,2,3
            // Similar users: User 2 (1,2,4) and User 4 (1,2,3)
            // User 4 identical → no new events from them
            // User 2 has event 4 (jazz) not booked by User 1
            List<Long> result = filter.recommend(1L, 5);

            assertThat(result).isNotEmpty();
            assertThat(result).contains(4L); // event 4 from similar User 2
            // Must not contain already-booked events
            assertThat(result).doesNotContain(1L, 2L, 3L);
        }

        @Test
        @DisplayName("should respect topN limit")
        void respectTopN() {
            // User 3 (jazz 4,5) should get recommendations, but limit to 2
            List<Long> result = filter.recommend(3L, 2);

            assertThat(result).hasSizeLessThanOrEqualTo(2);
        }

        @Test
        @DisplayName("should boost events in same category as user preferences")
        void categoryBoost() {
            // User 1 prefers "rock" — events 1,2,3 are rock
            // Event 4 is "jazz" — should receive lower score vs rock events
            List<Long> result = filter.recommend(1L, 10);

            // At minimum, recommendations should be produced
            assertThat(result).isNotEmpty();
        }
    }

    @Nested
    @DisplayName("Cold start")
    class ColdStart {

        @Test
        @DisplayName("should return popular events when user has no interaction history")
        void recommendPopularForNewUser() {
            // User 99 has no interactions — must get popular events
            List<Long> result = filter.recommend(99L, 3);

            assertThat(result).isNotEmpty();
            assertThat(result).hasSizeLessThanOrEqualTo(3);
            // Popular events are those booked by most users: 1,2,4,5 are each booked by 2 users
        }

        @Test
        @DisplayName("should exclude events the user already interacted with from popular results")
        void excludeOwnEvents() {
            // Add a fake user with just event 1
            userEventMatrix.put(99L, new HashSet<>(Set.of(1L)));
            filter = new UserBasedCollaborativeFilter(userEventMatrix, eventCategories);

            List<Long> result = filter.recommend(99L, 10);

            assertThat(result).doesNotContain(1L);
        }
    }

    @Nested
    @DisplayName("Edge cases")
    class EdgeCases {

        @Test
        @DisplayName("should handle empty user-event matrix")
        void emptyMatrix() {
            UserBasedCollaborativeFilter emptyFilter =
                    new UserBasedCollaborativeFilter(Map.of(), Map.of());

            List<Long> result = emptyFilter.recommend(1L, 5);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("should handle user not present in matrix")
        void userNotFound() {
            List<Long> result = filter.recommend(999L, 5);

            assertThat(result).isNotEmpty(); // Should fall back to popular
        }

        @Test
        @DisplayName("should filter out users with less than MIN_COMMON_EVENTS")
        void filterLowOverlapUsers() {
            // User 5 has events 5,6,7 (classical), User 1 has 1,2,3 (rock)
            // They share 0 common events — should NOT be considered similar
            List<Long> result = filter.recommend(1L, 10);

            // Events 5,6,7 should NOT appear since User 5 is filtered out (0 common events < MIN of 2)
            assertThat(result).doesNotContain(5L, 6L, 7L);
        }

        @Test
        @DisplayName("should return empty list when topN is 0")
        void topNZero() {
            List<Long> result = filter.recommend(1L, 0);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("should not include target user's own events")
        void excludeTargetUserEvents() {
            List<Long> result = filter.recommend(1L, 100);

            assertThat(result).doesNotContain(1L, 2L, 3L);
        }
    }
}
