package com.example.demo.major.repository;

import com.example.demo.major.entity.UserPointEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface UserPointRepository extends ListCrudRepository<UserPointEntity, String> {
    @Modifying
    @Transactional
    @Query("DELETE FROM UserPointEntity u WHERE u.userId = :userId")
    int deleteByUserId(String userId);

    @Transactional
    @Modifying
    @Query("""
            UPDATE UserPointEntity u
            set u.amount = u.amount+:amount
            , u.updatedAt = CASE WHEN u.updatedAt < :updatedAt THEN :updatedAt ELSE u.updatedAt END
            WHERE u.userId = :userId
            """)
    int plusAmount(
            String userId
            , Long amount
            , Long updatedAt
    );


    @Query("""
            FROM UserPointEntity u
            WHERE u.userId >:id
            ORDER BY u.userId ASC
            """)
    List<UserPointEntity> findAllNext(String id,  Pageable pageable);
}
