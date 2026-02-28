package com.example.demo.major.mq.facade;

import com.example.demo.core.support.time.ClockContext;
import com.example.demo.major.mq.constant.EventTopic;
import com.example.demo.major.mq.constant.MessageHeader;
import com.example.demo.major.mq.vo.UserPointChangedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@RequiredArgsConstructor
@Component
public class UserPointChangedProvider {

    private final RocketMQTemplate rocketMQTemplate;
    private final ObjectMapper objectMapper;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(UserPointChangedEvent event) {
        log.debug("handle user point changed event: {}", event);
        try{
            Message<String> message = MessageBuilder
                    .withPayload(objectMapper.writeValueAsString(event))
                    .setHeader(MessageHeader.SEND_TIME, ClockContext.now())
                    .build();

            rocketMQTemplate.send(EventTopic.USER_POINT_CHANGED, message);
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

}