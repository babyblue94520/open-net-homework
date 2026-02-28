package com.example.demo.major.controller;

import java.util.List;

import com.example.demo.major.vo.UserPoint;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.core.support.web.ResultData;
import com.example.demo.core.support.web.ResultHolder;
import com.example.demo.major.facade.UserPointLeaderboardFacade;
import com.example.demo.major.vo.UserScore;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("leaderboard/point")
public class UserPointLeaderboardController {

    private final UserPointLeaderboardFacade leaderboardFacade;

    @GetMapping
    public ResultData<List<UserPoint>> get() {
        return ResultHolder.out(leaderboardFacade.get());
    }

    @PostMapping("refresh")
    public ResultData<List<UserPoint>> refresh() {
        leaderboardFacade.refreshAll();
        return ResultHolder.out(leaderboardFacade.get());
    }
}
