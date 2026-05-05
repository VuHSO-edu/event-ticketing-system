package hus.vuhso.recommendation_service.controller;

import hus.vuhso.recommendation_service.service.RecommendationEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationEngine recommendationEngine;

    @GetMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> getRecommendations(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {

        List<Long> eventIds = recommendationEngine.getRecommendations(userId, limit);

        return ResponseEntity.ok(Map.of(
                "userId", userId,
                "count", eventIds.size(),
                "eventIds", eventIds
        ));
    }
}
