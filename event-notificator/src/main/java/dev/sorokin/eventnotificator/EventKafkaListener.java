package dev.sorokin.eventnotificator;


import dev.sorokin.eventnotificator.notification.NotificationService;
import dev.sorokin.kafka.EventChangeKafkaMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventKafkaListener {

    private final NotificationService notificationService;

    @KafkaListener(
            topics = "event-topic",
            containerFactory = "eventContainerFactory"
    )
    public void listenEvents(
            ConsumerRecord<Long, EventChangeKafkaMessage> record
    ) {
        EventChangeKafkaMessage message = record.value();

        log.info(
                "Received event from Kafka: topic={}, partition={}, offset={}, messageId={}",
                record.topic(),
                record.partition(),
                record.offset(),
                message.getMessageId()
        );

        notificationService.createNotificationEvent(message);
    }
}
