package com.couple.alarm.domain.notification.entity;

import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.global.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "notifications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationType type;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 500)
    private String body;

    private Long referenceId;

    @Column(length = 30)
    private String referenceType;

    private boolean isRead;

    public static Notification create(User recipient, NotificationType type,
                                       String title, String body,
                                       Long referenceId, String referenceType) {
        Notification notification = new Notification();
        notification.recipient = recipient;
        notification.type = type;
        notification.title = title;
        notification.body = body;
        notification.referenceId = referenceId;
        notification.referenceType = referenceType;
        notification.isRead = false;
        return notification;
    }

    public Notification markAsRead() {
        Notification updated = new Notification();
        updated.id = this.id;
        updated.recipient = this.recipient;
        updated.type = this.type;
        updated.title = this.title;
        updated.body = this.body;
        updated.referenceId = this.referenceId;
        updated.referenceType = this.referenceType;
        updated.isRead = true;
        return updated;
    }

    public enum NotificationType {
        COUPLE_REQUEST_RECEIVED,
        COUPLE_REQUEST_ACCEPTED,
        SCHEDULE_CREATED,
        SCHEDULE_REMINDER,
        SCHEDULE_UPDATED,
        SCHEDULE_CANCELLED
    }
}
