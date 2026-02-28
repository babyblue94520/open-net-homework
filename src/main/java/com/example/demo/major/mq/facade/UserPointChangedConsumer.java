package com.example.demo.major.mq.facade;

import com.example.demo.core.support.time.ClockContext;
import com.example.demo.major.mq.constant.ConsumerGroup;
import com.example.demo.major.mq.constant.EventTopic;
import com.example.demo.major.mq.constant.MessageHeader;
import com.example.demo.major.mq.vo.UserPointChangedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.MessageModel;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Function;

@Slf4j
@Service
@RocketMQMessageListener(
        topic = EventTopic.USER_POINT_CHANGED,
        consumerGroup = ConsumerGroup.USER_POINT_CHANGED,
        consumeMode = ConsumeMode.CONCURRENTLY,
        messageModel = MessageModel.CLUSTERING
)
public class UserPointChangedConsumer implements RocketMQListener<MessageExt> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final List<Consumer<UserPointChangedEvent>> listeners = new CopyOnWriteArrayList<>();

    @Override
    public void onMessage(MessageExt messageExt) {
        try {
            long now = ClockContext.now();
            String payload = new String(messageExt.getBody());
            String sendTimeStr = messageExt.getUserProperty(MessageHeader.SEND_TIME);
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