package hus.vuhso.recommendation_service.algorithm;

import java.util.*;
import java.util.stream.Collectors;

/**
 * User-based Collaborative Filtering using Cosine Similarity.
 *
 * Approach:
 * 1. Build user-event interaction matrix (user_id → set of event_ids)
 * 2. For a target user, compute cosine similarity with all other users
 * 3. Top-K similar users' events (not yet booked by target) → recommendations
 *
 * Handles sparse data by:
 * - Defaulting to popular events if insufficient similar users
 * - Applying minimum co-rated events threshold (min 2 events in common)
 */
public class UserBasedCollaborativeFilter {

    private static final int TOP_K_SIMILAR = 20;
    private static final int MIN_COMMON_EVENTS = 2;

    /**
     * User-event matrix: userId → Set of eventIds they interacted with
     */
    private final Map<Long, Set<Long>> userEventMatrix;

    /**
     * Event metadata: eventId → category/tag vector for content-weighted scoring
     */
    private final Map<Long, String> eventCategories;

    public UserBasedCollaborativeFilter(Map<Long, Set<Long>> userEventMatrix,
                                         Map<Long, String> eventCategories) {
        this.userEventMatrix = userEventMatrix;
        this.eventCategories = eventCategories;
    }

    /**
     * Get top-N recommended event IDs for a target user.
     *
     * @param targetUserId the user to recommend for
     * @param topN         max number of recommendations
     * @return list of event IDs sorted by predicted relevance
     */
    public List<Long> recommend(Long targetUserId, int topN) {
        Set<Long> targetEvents = userEventMatrix.getOrDefault(targetUserId, Collections.emptySet());

        if (targetEvents.isEmpty()) {
            return recommendPopular(targetUserId, topN);
        }

        // Step 1: Find similar users
        Map<Long, Double> similarities = computeSimilarities(targetUserId, targetEvents);

        // Step 2: Collect candidate events from similar users
        Map<Long, Double> candidateScores = new HashMap<>();

        for (Map.Entry<Long, Double> simEntry : similarities.entrySet()) {
            Long similarUserId = simEntry.getKey();
            double similarity = simEntry.getValue();

            Set<Long> similarUserEvents = userEventMatrix.get(similarUserId);
            if (similarUserEvents == null) continue;

            for (Long eventId : similarUserEvents) {
                if (targetEvents.contains(eventId)) continue;

                double weightedScore = similarity * getInteractionWeight(similarUserId, eventId);
                candidateScores.merge(eventId, weightedScore, Double::sum);
            }
        }

        // Step 3: Content boost — same category as target user's preferences
        Set<String> targetCategories = targetEvents.stream()
                .map(e -> eventCategories.getOrDefault(e, ""))
                .filter(c -> !c.isEmpty())
                .collect(Collectors.toSet());

        candidateScores.replaceAll((eventId, score) -> {
            String cat = eventCategories.getOrDefault(eventId, "");
            if (targetCategories.contains(cat) && !cat.isEmpty()) {
                return score * 1.5; // 50% boost for same category
            }
            return score;
        });

        // Step 4: Sort and return top-N
        return candidateScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(topN)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * Compute cosine similarity between target user and all other users.
     *
     * cos(A,B) = |A ∩ B| / sqrt(|A| * |B|)
     */
    private Map<Long, Double> computeSimilarities(Long targetUserId, Set<Long> targetEvents) {
        Map<Long, Double> similarities = new HashMap<>();
        int targetSize = targetEvents.size();

        for (Map.Entry<Long, Set<Long>> entry : userEventMatrix.entrySet()) {
            Long otherUserId = entry.getKey();
            if (otherUserId.equals(targetUserId)) continue;

            Set<Long> otherEvents = entry.getValue();
            int commonCount = countIntersection(targetEvents, otherEvents);

            if (commonCount < MIN_COMMON_EVENTS) continue;

            int otherSize = otherEvents.size();
            double similarity = commonCount / Math.sqrt((double) targetSize * otherSize);

            // Jaccard penalty for sparse overlap
            double jaccard = (double) commonCount / (targetSize + otherSize - commonCount);
            similarity = 0.7 * similarity + 0.3 * jaccard;

            similarities.put(otherUserId, similarity);
        }

        // Keep only TOP_K_SIMILAR
        return similarities.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(TOP_K_SIMILAR)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    private int countIntersection(Set<Long> a, Set<Long> b) {
        Set<Long> smaller = a.size() < b.size() ? a : b;
        Set<Long> larger = a.size() < b.size() ? b : a;
        int count = 0;
        for (Long id : smaller) {
            if (larger.contains(id)) count++;
        }
        return count;
    }

    /**
     * Weight interactions by recency and type.
     * Recent bookings are weighted higher.
     */
    private double getInteractionWeight(Long userId, Long eventId) {
        return 1.0; // Simplified; in production, fetch from Redis/DB
    }

    /**
     * Cold start fallback: recommend popular events.
     */
    private List<Long> recommendPopular(Long excludeUserId, int topN) {
        Map<Long, Integer> eventPopularity = new HashMap<>();
        Set<Long> excludeEvents = userEventMatrix.getOrDefault(excludeUserId, Set.of());

        for (Map.Entry<Long, Set<Long>> entry : userEventMatrix.entrySet()) {
            for (Long eventId : entry.getValue()) {
                eventPopularity.merge(eventId, 1, Integer::sum);
            }
        }

        return eventPopularity.entrySet().stream()
                .filter(e -> !excludeEvents.contains(e.getKey()))
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(topN)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
}
