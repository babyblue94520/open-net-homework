package com.example.demo.major.repository;

import com.example.demo.major.entity.UserPointHistoryEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface UserPointHistoryRepository extends ListCrudRepository<UserPointHistoryEntity, Long> {
    @Modifying
    @Transactional
    @Query("DELETE FROM UserPointHistoryEntity u WHERE u.userId = :userId")
    int deleteByUserId(String userId);

    @Transactional
    @Modifying
    @Query("""
            UPDATE UserPointHistoryEntity u
            SET u.reason = :reason
            WHERE u.id = :id
            """)
    int updateReason(Long id, String reason);
}
