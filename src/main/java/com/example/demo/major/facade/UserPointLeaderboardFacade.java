package com.example.demo.major.facade;

import java.util.Collections;
import java.util.List;

import com.example.demo.major.vo.UserPoint;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.example.demo.major.vo.UserScore;
import com.example.demo.major.mq.facade.UserPointChangedConsumer;
import com.example.demo.major.service.UserPointLeaderboardService;
import com.example.demo.major.service.UserPointService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class UserPointLeaderboardFacade implements InitializingBean {
    private final UserPointLeaderboardService leaderboardService;

    private final UserPointChangedConsumer userPointChangedConsumer;

    private final UserPointService userPointService;

    private List<UserPoint> cacheLeaderboard = Collections.emptyList();

    private final int topSize = 10;

    /**
     * Initializes after properties are set, registers event listeners, and performs
     * the first cache refresh.
     */
    @Override
    public void afterPropertiesSet() {
        userPointChangedConsumer.addListener((event) -> {
            update(event.getUserId());
        });
        refreshCache();
    }

    /**
     * Periodically refreshes the leaderboard cache.
     */
    @Scheduled(initialDelay = 10000, fixedDelay = 10000)
    public void refreshCache() {
        cacheLeaderboard = leaderboardService.findAll(topSize);
    }

    /**
     * Periodically trims leaderboard data (removes excess ranking information).
     */
    @Scheduled(initialDelay = 60 * 60 * 1000, fixedDelay = 60 * 60 * 1000)
    public void trim() {
        leaderboardService.trim();
    }

    /**
     * Gets the current leaderboard cache.
     *
     * @return leaderboard score list
     */
    public List<UserPoint> get() {
        return cacheLeaderboard;
    }

    /**
     * Updates leaderboard information for a specific user.
     *
     * @param userId user ID
     */
    public void update(String userId) {
        var userPoint = userPointService.find(userId);
        if (userPoint == null) {
            leaderboardService.delete(userId);
        } else {
            leaderboardService.update(userPoint);
        }
    }

    /**
     * Fully refreshes leaderboard data and cache.
     */
    public void refreshAll() {
        leaderboardService.refresh();
        refreshCache();
    }
}
