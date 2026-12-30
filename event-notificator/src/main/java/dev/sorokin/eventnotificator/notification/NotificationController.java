package dev.sorokin.eventnotificator.notification;

import dev.sorokin.eventnotificator.notification.dto.MarkNotificationsAsReadRequest;
import dev.sorokin.eventnotificator.notification.dto.NotificationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;



    @GetMapping
    public ResponseEntity<List<NotificationResponse>> showUnreadNotifications() {

        log.info("Got request for show Unread Notifications");

        return ResponseEntity
                .ok(notificationService.getUndreadNotifications());
    }


    @PostMapping
    public ResponseEntity<String> markAsRead(
            @Valid @RequestBody MarkNotificationsAsReadRequest notificationIds
            ) {

        log.info("Got request for mark notifications as read");

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(notificationService.markNotificationsAsRead(notificationIds));
    }
}
