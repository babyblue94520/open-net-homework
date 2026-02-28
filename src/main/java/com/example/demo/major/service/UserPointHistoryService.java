package com.example.demo.major.service;


import com.example.demo.major.entity.UserPointHistoryEntity;
import com.example.demo.major.repository.UserPointHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class UserPointHistoryService {

    private final UserPointHistoryRepository repository;

    public UserPointHistoryEntity insert(UserPointHistoryEntity userPointHistoryEntity) {
        return repository.save(userPointHistoryEntity);
    }

    public int updateReason(Long id, String reason) {
        if (id == null) return 0;
        if (reason == null) reason = "";
        return repository.updateReason(id, reason);
    }

    public int deleteByUserId(String userId) {
        return repository.deleteByUserId(userId);
    }
}
