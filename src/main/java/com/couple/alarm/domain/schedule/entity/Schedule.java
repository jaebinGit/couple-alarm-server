package com.couple.alarm.domain.schedule.entity;

import com.couple.alarm.domain.couple.entity.Couple;
import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.global.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "schedules")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Schedule extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "couple_id", nullable = false)
    private Couple couple;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private LocalDateTime startDateTime;

    private LocalDateTime endDateTime;

    @Column(length = 200)
    private String location;

    @Column(length = 512)
    private String locationUrl;

    private Integer reminderMinutesBefore;

    private boolean notificationSent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private ScheduleStatus status;

    public static Schedule create(Couple couple, User createdBy,
                                   String title, String description,
                                   LocalDateTime startDateTime, LocalDateTime endDateTime,
                                   String location, String locationUrl,
                                   Integer reminderMinutesBefore) {
        Schedule schedule = new Schedule();
        schedule.couple = couple;
        schedule.createdBy = createdBy;
        schedule.title = title;
        schedule.description = description;
        schedule.startDateTime = startDateTime;
        schedule.endDateTime = endDateTime;
        schedule.location = location;
        schedule.locationUrl = locationUrl;
        schedule.reminderMinutesBefore = reminderMinutesBefore != null ? reminderMinutesBefore : 30;
        schedule.notificationSent = false;
        schedule.status = ScheduleStatus.UPCOMING;
        return schedule;
    }

    public Schedule update(String title, String description,
                           LocalDateTime startDateTime, LocalDateTime endDateTime,
                           String location, String locationUrl,
                           Integer reminderMinutesBefore) {
        Schedule updated = new Schedule();
        updated.id = this.id;
        updated.couple = this.couple;
        updated.createdBy = this.createdBy;
        updated.title = title != null ? title : this.title;
        updated.description = description != null ? description : this.description;
        updated.startDateTime = startDateTime != null ? startDateTime : this.startDateTime;
        updated.endDateTime = endDateTime != null ? endDateTime : this.endDateTime;
        updated.location = location != null ? location : this.location;
        updated.locationUrl = locationUrl != null ? locationUrl : this.locationUrl;
        updated.reminderMinutesBefore = reminderMinutesBefore != null ? reminderMinutesBefore : this.reminderMinutesBefore;
        updated.notificationSent = this.notificationSent;
        updated.status = this.status;
        return updated;
    }

    public Schedule markNotificationSent() {
        Schedule updated = new Schedule();
        updated.id = this.id;
        updated.couple = this.couple;
        updated.createdBy = this.createdBy;
        updated.title = this.title;
        updated.description = this.description;
        updated.startDateTime = this.startDateTime;
        updated.endDateTime = this.endDateTime;
        updated.location = this.location;
        updated.locationUrl = this.locationUrl;
        updated.reminderMinutesBefore = this.reminderMinutesBefore;
        updated.notificationSent = true;
        updated.status = this.status;
        return updated;
    }

    public Schedule cancel() {
        Schedule updated = new Schedule();
        updated.id = this.id;
        updated.couple = this.couple;
        updated.createdBy = this.createdBy;
        updated.title = this.title;
        updated.description = this.description;
        updated.startDateTime = this.startDateTime;
        updated.endDateTime = this.endDateTime;
        updated.location = this.location;
        updated.locationUrl = this.locationUrl;
        updated.reminderMinutesBefore = this.reminderMinutesBefore;
        updated.notificationSent = this.notificationSent;
        updated.status = ScheduleStatus.CANCELLED;
        return updated;
    }

    public enum ScheduleStatus {
        UPCOMING,
        COMPLETED,
        CANCELLED
    }
}
