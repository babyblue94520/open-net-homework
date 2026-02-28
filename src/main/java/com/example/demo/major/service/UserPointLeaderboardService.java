package com.example.demo.major.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.stream.Collectors;

import com.example.demo.major.vo.UserPoint;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import com.example.demo.major.vo.UserScore;
import com.example.demo.major.entity.UserPointEntity;
import com.example.demo.major.repository.UserPointRepository;

import lombok.RequiredArgsConstructor;

/**
 * Service for managing the user point leaderboard.
 * This service uses Redis ZSET to maintain a real-time leaderboard of top
 * users.
 */
@RequiredArgsConstructor
@Service
public class UserPointLeaderboardService {
    /**
     * Redis key used for the leaderboard Sorted Set.
     */
    private final static String REDIS_LEADERBOARD_KEY = "leaderboard:points";

    /**
     * Maximum number of top users maintained in the leaderboard.
     */
    private final static int REDIS_LEADERBOARD_MAX_SIZE = 10000;

    private final RedisTemplate<String, String> redisTemplate;

    private final UserPointRepository repository;

    /**
     * Retrieves the top scores from the leaderboard.
     *
     * @param size number of top scores to retrieve
     * @return list of user scores
     */
    public List<UserPoint> findAll(int size) {
        Set<ZSetOperations.TypedTuple<String>> typedTuples = redisTemplate.opsForZSet()
                .reverseRangeWithScores(REDIS_LEADERBOARD_KEY, 0, size - 1L);
        if (typedTuples == null || typedTuples.isEmpty())
            return List.of();

        List<UserPoint> result = new ArrayList<>(typedTuples.size());
        for (ZSetOperations.TypedTuple<String> tuple : typedTuples) {
            result.add(new UserPoint(tuple.getValue(), Objects.requireNonNullElse(tuple.getScore(), 0.0).longValue()));
        }
        return result;
    }

    /**
     * Updates or adds a user's score in the leaderboard.
     *
     * @param entity the user point entity containing updated information
     */
    public void update(UserPointEntity entity) {
        if (entity == null || entity.getUserId() == null || entity.getAmount() == null) {
            return;
        }
        redisTemplate.opsForZSet().add(REDIS_LEADERBOARD_KEY, entity.getUserId(), getScore(entity));
    }

    /**
     * Removes a user from the leaderboard.
     *
     * @param userId ID of the user to remove
     */
    public void delete(String userId) {
        redisTemplate.opsForZSet().remove(REDIS_LEADERBOARD_KEY, userId);
    }

    /**
     * Rebuilds the leaderboard from the database.
     * This is a resource-intensive operation that scans all user points and
     * identifies the top performers to populate into Redis.
     */
    public void refresh() {
        PriorityQueue<UserScore> queue = new PriorityQueue<>(
                Comparator.comparingDouble(UserScore::getScore).reversed());
        var pageable = Pageable.ofSize(1000);
        List<UserPointEntity> result;

        String userId = "";
        do {
            result = repository.findAllNext(userId, pageable);
            for (UserPointEntity userPoint : result) {
                userId = userPoint.getUserId();
                var userScore = new UserScore(userPoint.getUserId(), getScore(userPoint));
                if (queue.size() < REDIS_LEADERBOARD_MAX_SIZE) {
                    queue.offer(userScore);
                } else if (userScore.getScore() > queue.peek().getScore()) {
                    queue.poll();
                    queue.offer(userScore);
                }
            }
        } while (!result.isEmpty());

        Set<ZSetOperations.TypedTuple<String>> tuples = queue.stream()
                .map(up -> new DefaultTypedTuple<>(up.getUserId(), up.getScore()))
                .collect(Collectors.toSet());

        redisTemplate.opsForZSet().add(REDIS_LEADERBOARD_KEY, tuples);
    }

    /**
     * Trims the leaderboard to the defined maximum size.
     */
    public void trim() {
        redisTemplate.opsForZSet().removeRange(REDIS_LEADERBOARD_KEY, 0, REDIS_LEADERBOARD_MAX_SIZE * -1 - 1L);
    }

    /**
     * Calculates a stable score for the leaderboard.
     * The score includes a decimal component based on the update timestamp
     * to ensure stable sorting for users with identical point amounts.
     *
     * @param entity the user point entity
     * @return the calculated score
     */
    private Double getScore(UserPointEntity entity) {
        if (entity.getAmount() == 0)
            return 0.0;
        long baseTime = 4000000000000L;
        long relativeSeconds = (baseTime - Objects.requireNonNullElse(entity.getUpdatedAt(), 0L)) / 1000L;
        return entity.getAmount() + (relativeSeconds / 10000000000.0);
    }
}
