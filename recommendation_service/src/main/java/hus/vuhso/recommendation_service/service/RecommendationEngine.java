package hus.vuhso.recommendation_service.service;

import hus.vuhso.recommendation_service.algorithm.UserBasedCollaborativeFilter;
import hus.vuhso.recommendation_service.entity.UserEventInteraction;
import hus.vuhso.recommendation_service.repository.UserEventInteractionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core recommendation engine.
 *
 * Strategy:
 * - Hot path: Redis cache (rec:user:{id}) — ~1ms lookup
 * - Warm path: In-memory matrix refresh every 60s
 * - Cold path: DB query for matrix rebuild
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationEngine {

    private final StringRedisTemplate redisTemplate;
    private final UserEventInteractionRepository interactionRepository;

    private volatile Map<Long, Set<Long>> cachedMatrix = Map.of();
    private volatile Map<Long, String> cachedCategories = Map.of();

    private static final String REC_PREFIX = "rec:user:";
    private static final Duration CACHE_TTL = Duration.ofHours(1);
    private static final int DEFAULT_TOP_N = 10;

    /**
     * Get recommendations for a user.
     * Tier 1: Redis cache
     * Tier 2: In-memory matrix compute
     */
    public List<Long> getRecommendations(Long userId, int topN) {
        // Tier 1: Redis cache
        String cacheKey = REC_PREFIX + userId;
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null && !cached.isEmpty()) {
            return Arrays.stream(cached.split(","))
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
        }

        // Tier 2: Compute
        List<Long> recs = computeRecommendations(userId, topN);

        // Store in Redis
        if (!recs.isEmpty()) {
            redisTemplate.opsForValue().set(cacheKey,
                    recs.stream().map(String::valueOf).collect(Collectors.joining(",")),
                    CACHE_TTL);
        }

        return recs;
    }

    /**
     * Invalidate cache when user books a new event.
     */
    public void invalidateCache(Long userId) {
        redisTemplate.delete(REC_PREFIX + userId);
    }

    /**
     * Refresh in-memory matrix every 60 seconds.
     */
    @Scheduled(fixedRate = 60_000)
    public void refreshMatrix() {
        List<UserEventInteraction> allInteractions = interactionRepository.findAll();

        Map<Long, Set<Long>> matrix = new HashMap<>();
        for (UserEventInteraction interaction : allInteractions) {
            matrix.computeIfAbsent(interaction.getUserId(), k -> new HashSet<>())
                    .add(interaction.getEventId());
        }
        this.cachedMatrix = matrix;

        log.info("Matrix refreshed: {} users, {} interactions",
                matrix.size(), allInteractions.size());
    }

    private List<Long> computeRecommendations(Long userId, int topN) {
        UserBasedCollaborativeFilter cf = new UserBasedCollaborativeFilter(
                cachedMatrix, cachedCategories);
        return cf.recommend(userId, topN > 0 ? topN : DEFAULT_TOP_N);
    }
}
