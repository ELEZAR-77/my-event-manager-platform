package dev.sorokin.eventnotificator.notification.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record MarkNotificationsAsReadRequest(
        @Schema(
                description = "Список ID уведомлений для пометки как прочитанные",
                example = "[1, 2, 3]"
        )
        @NotEmpty
        List<@NotNull Long> notificationIds
) {
}
