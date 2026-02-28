package com.example.demo.major.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.major.entity.UserPointEntity;
import com.example.demo.major.repository.UserPointRepository;

@ExtendWith(MockitoExtension.class)
class UserPointServiceTest {

    @Mock
    private UserPointRepository repository;

    @InjectMocks
    private UserPointService service;

    @Test
    void isExist_WhenUserExists_ReturnsTrue() {
        String userId = "testUser";
        when(repository.findById(userId)).thenReturn(Optional.of(new UserPointEntity()));

        boolean exists = service.isExist(userId);

        assertTrue(exists);
        verify(repository).findById(userId);
    }

    @Test
    void isExist_WhenUserDoesNotExist_ReturnsFalse() {
        String userId = "unknownUser";
        when(repository.findById(userId)).thenReturn(Optional.empty());

        boolean exists = service.isExist(userId);

        assertFalse(exists);
    }

    @Test
    void find_WhenUserExists_ReturnsEntity() {
        String userId = "testUser";
        UserPointEntity expected = new UserPointEntity();
        expected.setUserId(userId);
        when(repository.findById(userId)).thenReturn(Optional.of(expected));

        UserPointEntity actual = service.find(userId);

        assertEquals(expected, actual);
    }

    @Test
    void insert_WithValidEntity_SavesAndReturnsEntity() {
        UserPointEntity entity = new UserPointEntity();
        entity.setUserId("newUser");
        when(repository.save(entity)).thenReturn(entity);

        UserPointEntity saved = service.insert(entity);

        assertEquals(entity, saved);
        verify(repository).save(entity);
    }

    @Test
    void insert_WithNullEntity_ThrowsAssertionError() {
        assertThrows(IllegalArgumentException.class, () -> service.insert(null));
    }

    @Test
    void plusAmount_CallsRepository() {
        String userId = "testUser";
        Long amount = 50L;
        Long updatedAt = System.currentTimeMillis();
        when(repository.plusAmount(userId, amount, updatedAt)).thenReturn(1);

        int result = service.plusAmount(userId, amount, updatedAt);

        assertEquals(1, result);
        verify(repository).plusAmount(userId, amount, updatedAt);
    }

    @Test
    void deleteByUserId_WithValidId_CallsRepository() {
        String userId = "testUser";

        service.deleteByUserId(userId);

        verify(repository).deleteByUserId(userId);
    }

    @Test
    void deleteByUserId_WithEmptyId_DoesNotCallRepository() {
        service.deleteByUserId("");
        verify(repository, never()).deleteByUserId(anyString());
    }
}
