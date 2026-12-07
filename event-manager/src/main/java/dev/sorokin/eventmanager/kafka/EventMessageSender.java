package dev.sorokin.eventmanager.kafka;

import dev.sorokin.kafka.EventChangeKafkaMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
@RequiredArgsConstructor
public class EventMessageSender {

    private final KafkaTemplate<Long, EventChangeKafkaMessage> kafkaTemplate;


    public void sendEvent(EventChangeKafkaMessage changeKafkaMessage) {
        log.info("Sending message: event={}", changeKafkaMessage);

        CompletableFuture<SendResult<Long, EventChangeKafkaMessage>> result = kafkaTemplate.send(
                "event-topic",
                changeKafkaMessage.getEventId(),
                changeKafkaMessage
        );

        result.thenAccept(
                sendResult -> log.info("Send successful"));

    }
}
