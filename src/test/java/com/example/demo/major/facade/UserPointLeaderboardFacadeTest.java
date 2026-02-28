package com.example.demo.major.facade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.major.vo.UserScore;
import com.example.demo.major.entity.UserPointEntity;
import com.example.demo.major.mq.facade.UserPointChangedConsumer;
import com.example.demo.major.service.UserPointLeaderboardService;
import com.example.demo.major.service.UserPointService;

@ExtendWith(MockitoExtension.class)
class UserPointLeaderboardFacadeTest {

    @Mock
    private UserPointLeaderboardService leaderboardService;

    @Mock
    private UserPointChangedConsumer userPointChangedConsumer;

    @Mock
    private UserPointService userPointService;

    @InjectMocks
    private UserPointLeaderboardFacade facade;

    @Test
    void afterPropertiesSet_RegistersListenerAndRefreshesCache() {
        facade.afterPropertiesSet();

        verify(userPointChangedConsumer).addListener(any());
        verify(leaderboardService).findAll(anyInt());
    }

    @Test
    void refreshCache_UpdatesCacheLeaderboard() {
        List<UserScore> expected = List.of(new UserScore());
        when(leaderboardService.findAll(anyInt())).thenReturn(expected);

        facade.refreshCache();

        assertEquals(expected, facade.get());
    }

    @Test
    void update_WhenUserPointExists_UpdatesLeaderboard() {
        String userId = "testUser";
        UserPointEntity entity = new UserPointEntity();
        when(userPointService.find(userId)).thenReturn(entity);

        facade.update(userId);

        verify(leaderboardService).update(entity);
    }

    @Test
    void update_WhenUserPointDoesNotExist_DeletesFromLeaderboard() {
        String userId = "unknownUser";
        when(userPointService.find(userId)).thenReturn(null);

        facade.update(userId);

        verify(leaderboardService).delete(userId);
    }

    @Test
    void refreshAll_RefreshesServiceAndCache() {
        facade.refreshAll();

        verify(leaderboardService).refresh();
        verify(leaderboardService).findAll(anyInt());
    }
}
