package com.example.demo.major.mq.facade;

import com.example.demo.core.support.time.ClockContext;
import com.example.demo.major.mq.constant.EventTopic;
import com.example.demo.major.mq.constant.MessageHeader;
import com.example.demo.major.mq.vo.UserPointChangedEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.nats.client.Connection;
import io.nats.client.impl.Headers;
import io.nats.client.impl.NatsMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@RequiredArgsConstructor
@Component
public class NatsUserPointChangedProvider {
    private final Connection natsConnection;
    private final ObjectMapper objectMapper;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(UserPointChangedEvent event) {
        Headers headers = new Headers();
        headers.put(MessageHeader.SEND_TIME, String.valueOf(ClockContext.now()));

        try {
            NatsMessage msg = NatsMessage.builder()
                    .subject(EventTopic.USER_POINT_CHANGED)
                    .headers(headers)
                    .data(objectMapper.writeValueAsString(event).getBytes())
                    .build();
            natsConnection.publish(msg);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}