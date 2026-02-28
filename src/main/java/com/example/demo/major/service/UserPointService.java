package com.example.demo.major.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import com.example.demo.major.constant.CacheNames;
import com.example.demo.major.entity.UserPointEntity;
import com.example.demo.major.repository.UserPointRepository;

import io.micrometer.common.util.StringUtils;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class UserPointService {

    private final UserPointRepository repository;

    /**
     * Checks if a specific user exists.
     *
     * @param userId user ID
     * @return true if exists, false otherwise
     */
    @Cacheable(
            cacheNames = CacheNames.USER_POINTS_EXIST
            , key = "#userId"
            , unless = "#result == null"
    )
    public boolean isExist(String userId) {
        if (StringUtils.isEmpty(userId))
            return false;
        var entity = repository.findById(userId).orElse(null);
        return entity != null;
    }

    /**
     * Gets the point entity for a specific user.
     *
     * @param userId user ID
     * @return user point entity, or null if not found
     */
    @Cacheable(
            cacheNames = CacheNames.USER_POINTS
            , key = "#userId"
            , unless = "#result == null"
    )
    public UserPointEntity find(String userId) {
        if (StringUtils.isEmpty(userId))
            return null;
        return repository.findById(userId).orElse(null);
    }

    /**
     * Inserts a new user point entity.
     *
     * @param entity the point entity to insert
     * @return the saved entity
     */
    @CacheEvict(
            cacheNames = {
                    CacheNames.USER_POINTS
                    , CacheNames.USER_POINTS_EXIST
            }
            , key = "#entity.userId"
            , condition = "#entity != null"
    )
    public UserPointEntity insert(UserPointEntity entity) {
        verify(entity);
        return repository.save(entity);
    }

    /**
     * Increases the point amount for a specific user.
     *
     * @param userId    user ID
     * @param amount    amount to add
     * @param updatedAt update timestamp
     * @return number of affected rows
     */
    @CacheEvict(
            cacheNames = CacheNames.USER_POINTS
            , key = "#userId"
            , condition = "#userId != null"
    )
    public int plusAmount(
            @NotNull String userId, @NotNull Long amount, @NotNull Long updatedAt) {
        return repository.plusAmount(userId, amount, updatedAt);
    }

    /**
     * Deletes point records for a specific user.
     *
     * @param userId user ID
     */
    @CacheEvict(
            cacheNames = {
                    CacheNames.USER_POINTS
                    , CacheNames.USER_POINTS_EXIST
            }
            , key = "#userId"
            , condition = "#userId != null"
    )
    public void deleteByUserId(String userId) {
        if (StringUtils.isEmpty(userId))
            return;
        repository.deleteByUserId(userId);
    }

    /**
     * Verifies user point entity.
     *
     * @param userPointEntity point entity
     */
    private void verify(UserPointEntity userPointEntity) {
        Assert.notNull(userPointEntity, "User point entity cannot be null.");
        Assert.hasLength(userPointEntity.getUserId(), "User id cannot be empty.");
    }
}
