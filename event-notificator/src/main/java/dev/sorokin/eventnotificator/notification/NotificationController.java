package dev.sorokin.eventnotificator.notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;



    @GetMapping
    public ResponseEntity<List<NotificationEntity>> showUnreadNotifications() {

        log.info("Got request for show Unread Notifications");

        return ResponseEntity
                .ok(notificationService.getUndreadNotifications());
    }

}
