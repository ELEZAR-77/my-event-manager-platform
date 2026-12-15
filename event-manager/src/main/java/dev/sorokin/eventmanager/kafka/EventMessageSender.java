package dev.sorokin.eventmanager.kafka;

import dev.sorokin.kafka.EventChangeKafkaMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Component
@Slf4j
@RequiredArgsConstructor
public class EventMessageSender {

    private final KafkaTemplate<Long, EventChangeKafkaMessage> kafkaTemplate;


    public void sendEvent(EventChangeKafkaMessage changeKafkaMessage) {
//        log.info("Sending message: event={}", changeKafkaMessage);
//
//        CompletableFuture<SendResult<Long, EventChangeKafkaMessage>> result = kafkaTemplate.send(
//                "event-topic",
//                changeKafkaMessage.getEventId(),
//                changeKafkaMessage
//        );
//
//        result.thenAccept(
//                sendResult -> log.info("Send successful"));

        try {
            SendResult<Long, EventChangeKafkaMessage> result = kafkaTemplate.send(
                    "event-topic",
                    changeKafkaMessage.getEventId(),
                    changeKafkaMessage
            ).get();

            log.info(
                    "Send successful: topic={}, partition={}, offset={}",
                    result.getRecordMetadata().topic(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset()
            );

        } catch (ExecutionException e) {
            throw new RuntimeException("Failed to send event to Kafka");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new RuntimeException("Kafka sending was interrupted", e);
        }
    }
}
