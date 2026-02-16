package com.couple.alarm.domain.notification.dto;

import com.couple.alarm.domain.notification.entity.Notification;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class NotificationResponse {

    private final Long id;
    private final String type;
    private final String title;
    private final String body;
    private final Long referenceId;
    private final String referenceType;
    private final boolean isRead;
    private final LocalDateTime createdAt;

    private NotificationResponse(Notification notification) {
        this.id = notification.getId();
        this.type = notification.getType().name();
        this.title = notification.getTitle();
        this.body = notification.getBody();
        this.referenceId = notification.getReferenceId();
        this.referenceType = notification.getReferenceType();
        this.isRead = notification.isRead();
        this.createdAt = notification.getCreatedAt();
    }

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(notification);
    }
}
