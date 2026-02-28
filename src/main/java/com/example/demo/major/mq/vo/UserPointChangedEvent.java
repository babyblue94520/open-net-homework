package com.example.demo.major.mq.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class UserPointChangedEvent {
    private String userId;
}
