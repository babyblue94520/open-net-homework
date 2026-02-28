package com.example.demo.major.facade;

import java.util.Objects;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.core.support.time.ClockContext;
import com.example.demo.major.vo.UserPointPlusRequest;
import com.example.demo.major.entity.UserPointEntity;
import com.example.demo.major.entity.UserPointHistoryEntity;
import com.example.demo.major.mq.vo.UserPointChangedEvent;
import com.example.demo.major.service.UserPointHistoryService;
import com.example.demo.major.service.UserPointService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class UserPointFacade {
    private final UserPointService userPointService;

    private final UserPointHistoryService userPointHistoryService;

    private final ApplicationEventPublisher eventPublisher;

    /**
     * Gets points information for a specific user.
     *
     * @param userId user ID
     * @return User point entity
     */
    public UserPointEntity get(String userId) {
        return userPointService.find(userId);
    }

    /**
     * Adds user points, records history, and publishes an event.
     *
     * @param request parameter for adding points
     * @return generated point history entity
     */
    @Transactional
    public UserPointHistoryEntity add(@Valid UserPointPlusRequest request) {
        process(request, 0);
        var history = addHistory(request);

        publishEvent(request.getUserId());
        return history;
    }

    /**
     * Processes point addition logic (including retry mechanism).
     *
     * @param request    point request
     * @param retryCount current retry count
     */
    private void process(UserPointPlusRequest request, int retryCount) {
        var now = ClockContext.now();
        var exist = userPointService.isExist(request.getUserId());
        try {
            if (exist) {
                userPointService.plusAmount(request.getUserId(), request.getAmount(), now);
            } else {
                var userPoint = new UserPointEntity();
                userPoint.setUserId(request.getUserId());
                userPoint.setAmount(request.getAmount());
                userPoint.setCreatedAt(now);
                userPoint.setUpdatedAt(now);
                userPointService.insert(userPoint);
            }
        } catch (Exception e) {
            if (retryCount < 3) {
                process(request, retryCount + 1);
            } else {
                throw e;
            }
        }
    }

    /**
     * Creates and stores point modification history.
     *
     * @param request point request
     * @return generated point history entity
     */
    private UserPointHistoryEntity addHistory(UserPointPlusRequest request) {
        var history = new UserPointHistoryEntity();
        history.setUserId(request.getUserId());
        history.setAmount(Objects.requireNonNullElse(request.getAmount(), 0L));
        history.setReason(Objects.requireNonNullElse(request.getReason(), ""));
        history.setCreatedAt(ClockContext.now());
        return userPointHistoryService.insert(history);
    }

    /**
     * Updates the reason for a point record.
     *
     * @param id     history record ID
     * @param reason new reason
     */
    public void modifyReason(Long id, String reason) {
        userPointHistoryService.updateReason(id, reason);
    }

    /**
     * Removes user points and their history records.
     *
     * @param userId user ID
     */
    @Transactional
    public void remove(String userId) {
        userPointHistoryService.deleteByUserId(userId);
        userPointService.deleteByUserId(userId);
        publishEvent(userId);
    }

    /**
     * Publishes a point change event.
     *
     * @param userId user ID
     */
    private void publishEvent(String userId) {
        var event = new UserPointChangedEvent();
        event.setUserId(userId);
        eventPublisher.publishEvent(event);
    }
}
