package com.example.demo.major.facade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import com.example.demo.major.entity.UserPointEntity;
import com.example.demo.major.entity.UserPointHistoryEntity;
import com.example.demo.major.mq.vo.UserPointChangedEvent;
import com.example.demo.major.service.UserPointHistoryService;
import com.example.demo.major.service.UserPointService;
import com.example.demo.major.vo.UserPointPlusRequest;

@ExtendWith(MockitoExtension.class)
class UserPointFacadeTest {

    @Mock
    private UserPointService userPointService;

    @Mock
    private UserPointHistoryService userPointHistoryService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private UserPointFacade facade;

    @Test
    void get_ReturnsEntityFromService() {
        String userId = "testUser";
        UserPointEntity expected = new UserPointEntity();
        when(userPointService.find(userId)).thenReturn(expected);

        UserPointEntity actual = facade.get(userId);

        assertEquals(expected, actual);
    }

    @Test
    void add_WhenUserExists_PlusAmountAndSavesHistory() {
        UserPointPlusRequest request = new UserPointPlusRequest();
        request.setUserId("testUser");
        request.setAmount(100L);
        request.setReason("Test Reason");

        when(userPointService.isExist(request.getUserId())).thenReturn(true);
        when(userPointHistoryService.insert(any(UserPointHistoryEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserPointHistoryEntity history = facade.add(request);

        assertNotNull(history);
        assertEquals(request.getUserId(), history.getUserId());
        verify(userPointService).plusAmount(eq(request.getUserId()), eq(request.getAmount()), anyLong());
        verify(userPointHistoryService).insert(any(UserPointHistoryEntity.class));
        verify(eventPublisher).publishEvent(any(UserPointChangedEvent.class));
    }

    @Test
    void add_WhenUserDoesNotExist_InsertsNewUserAndSavesHistory() {
        UserPointPlusRequest request = new UserPointPlusRequest();
        request.setUserId("newUser");
        request.setAmount(100L);

        when(userPointService.isExist(request.getUserId())).thenReturn(false);
        when(userPointHistoryService.insert(any(UserPointHistoryEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        facade.add(request);

        verify(userPointService).insert(any(UserPointEntity.class));
        verify(userPointHistoryService).insert(any(UserPointHistoryEntity.class));
        verify(eventPublisher).publishEvent(any(UserPointChangedEvent.class));
    }

    @Test
    void add_RetryLogic_ExecutesProcessMultipleTimes() {
        UserPointPlusRequest request = new UserPointPlusRequest();
        request.setUserId("testUser");
        request.setAmount(100L);

        when(userPointService.isExist(request.getUserId())).thenThrow(new RuntimeException("DB Error"));

        assertThrows(RuntimeException.class, () -> facade.add(request));

        // it should retry 3 times, so total 4 calls (initial + 3 retries)
        verify(userPointService, times(4)).isExist(request.getUserId());
    }

    @Test
    void updateReason_CallsService() {
        Long historyId = 1L;
        String reason = "New Reason";

        facade.modifyReason(historyId, reason);

        verify(userPointHistoryService).updateReason(historyId, reason);
    }

    @Test
    void remove_DeletesPointsAndHistoryAndPublishesEvent() {
        String userId = "testUser";

        facade.remove(userId);

        verify(userPointHistoryService).deleteByUserId(userId);
        verify(userPointService).deleteByUserId(userId);
        verify(eventPublisher).publishEvent(any(UserPointChangedEvent.class));
    }
}
