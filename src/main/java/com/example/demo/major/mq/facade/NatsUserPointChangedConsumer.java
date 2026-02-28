package com.example.demo.major.mq.facade;

import com.example.demo.core.support.time.ClockContext;
import com.example.demo.major.mq.constant.ConsumerGroup;
import com.example.demo.major.mq.constant.EventTopic;
import com.example.demo.major.mq.constant.MessageHeader;
import com.example.demo.major.mq.vo.UserPointChangedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.nats.client.Connection;
import io.nats.client.Dispatcher;
import io.nats.client.Message;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

@Slf4j
@Service
@RequiredArgsConstructor
public class NatsUserPointChangedConsumer implements InitializingBean {
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final Connection natsConnection;

    private final List<Consumer<UserPointChangedEvent>> listeners = new CopyOnWriteArrayList<>();


    @Override
    public void afterPropertiesSet() throws Exception {
        Dispatcher dispatcher = natsConnection.createDispatcher(this::onMessage);
        dispatcher.subscribe(EventTopic.USER_POINT_CHANGED, ConsumerGroup.USER_POINT_CHANGED);
    }

    private void onMessage(Message message) {
        try {
            long now = ClockContext.now();
            String payload = new String(message.getData());

            String sendTimeStr = message.getHeaders().getFirst(MessageHeader.SEND_TIME);
            if (sendTimeStr != null) {
                long sendTime = Long.parseLong(sendTimeStr);
                log.debug("Changed Event [ {} ms]: {}", now - sendTime, payload);
            } else {
                log.debug("Changed Event: {}", payload);
            }

            UserPointChangedEvent event = objectMapper.readValue(payload, UserPointChangedEvent.class);

            for (Consumer<UserPointChangedEvent> listener : listeners) {
                try {
                    listener.accept(event);
                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                }
            }

        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }


    public void addListener(Consumer<UserPointChangedEvent> listener) {
        if (listener == null) return;
        listeners.add(listener);
    }

}