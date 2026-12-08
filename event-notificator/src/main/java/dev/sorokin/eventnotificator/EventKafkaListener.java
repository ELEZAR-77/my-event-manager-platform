package dev.sorokin.eventnotificator;


import dev.sorokin.kafka.EventChangeKafkaMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EventKafkaListener {

    @KafkaListener(topics = "event-topic", containerFactory = "eventContainerFactory")
    public void listenEvents(
            ConsumerRecord<Long, EventChangeKafkaMessage> record
    ) {
        log.info("Get event from event-manager: event={}", record.value());

        EventChangeKafkaMessage message = record.value();

        log.info(message.toString());
    }
}
