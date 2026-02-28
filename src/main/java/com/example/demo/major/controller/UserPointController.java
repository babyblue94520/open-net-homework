package com.example.demo.major.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.core.support.web.ResultData;
import com.example.demo.core.support.web.ResultHolder;
import com.example.demo.major.entity.UserPointEntity;
import com.example.demo.major.entity.UserPointHistoryEntity;
import com.example.demo.major.facade.UserPointFacade;
import com.example.demo.major.vo.UserPointPlusRequest;
import com.example.demo.major.vo.UserPointUpdateReasonRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("user/points")
public class UserPointController {

    private final UserPointFacade facade;

    @GetMapping("{userId}")
    public ResultData<UserPointEntity> get(
            @PathVariable String userId) {
        return ResultHolder.out(facade.get(userId));
    }

    @PostMapping
    public ResultData<UserPointHistoryEntity> add(
            @Valid @RequestBody UserPointPlusRequest request) {
        return ResultHolder.out(facade.add(request));
    }

    @DeleteMapping("{userId}")
    public ResultData<String> remove(
            @PathVariable String userId) {
        facade.remove(userId);
        return ResultHolder.out("User points deleted successfully");
    }

    @PutMapping("history/{id}")
    public ResultData<String> modifyReason(
            @PathVariable Long id, @Valid @RequestBody UserPointUpdateReasonRequest request) {
        facade.modifyReason(id, request.getReason());
        return ResultHolder.out("Reason updated successfully");
    }

}
