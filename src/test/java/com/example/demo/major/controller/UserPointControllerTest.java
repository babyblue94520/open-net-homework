package com.example.demo.major.controller;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.major.entity.UserPointEntity;
import com.example.demo.major.entity.UserPointHistoryEntity;
import com.example.demo.major.facade.UserPointFacade;
import com.example.demo.major.vo.UserPointPlusRequest;
import com.example.demo.major.vo.UserPointUpdateReasonRequest;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(controllers = UserPointController.class)
class UserPointControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserPointFacade facade;

    @MockitoBean
    private io.micrometer.tracing.Tracer tracer;

    @MockitoBean
    private io.micrometer.observation.ObservationRegistry observationRegistry;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void addPoints_ReturnsOk() throws Exception {
        UserPointPlusRequest request = new UserPointPlusRequest();
        request.setUserId("testUser");
        request.setAmount(100L);
        request.setReason("Test Reason");

        UserPointHistoryEntity history = new UserPointHistoryEntity();
        history.setId(1L);
        when(facade.add(any(UserPointPlusRequest.class))).thenReturn(history);

        mockMvc.perform(post("/user/points")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id", is(1)));
    }

    @Test
    void getTotalPoints_ReturnsOk() throws Exception {
        String userId = "testUser";
        UserPointEntity entity = new UserPointEntity();
        entity.setUserId(userId);
        entity.setAmount(100L);
        when(facade.get(userId)).thenReturn(entity);

        mockMvc.perform(get("/user/points/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userId", is(userId)))
                .andExpect(jsonPath("$.data.amount", is(100)));
    }

    @Test
    void updateReason_ReturnsOk() throws Exception {
        Long id = 1L;
        String reason = "New Reason";
        UserPointUpdateReasonRequest request = new UserPointUpdateReasonRequest();
        request.setReason(reason);

        mockMvc.perform(put("/user/points/history/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Reason updated successfully"));

        verify(facade).modifyReason(id, reason);
    }

    @Test
    void deleteUserPoints_ReturnsOk() throws Exception {
        String userId = "testUser";

        mockMvc.perform(delete("/user/points/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("User points deleted successfully"));

        verify(facade).remove(userId);
    }
}
