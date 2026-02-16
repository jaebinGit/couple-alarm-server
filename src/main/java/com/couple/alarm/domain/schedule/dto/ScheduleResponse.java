package com.couple.alarm.domain.schedule.dto;

import com.couple.alarm.domain.schedule.entity.Schedule;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ScheduleResponse {

    private final Long id;
    private final Long coupleId;
    private final Long createdById;
    private final String createdByNickname;
    private final String title;
    private final String description;
    private final LocalDateTime startDateTime;
    private final LocalDateTime endDateTime;
    private final String location;
    private final String locationUrl;
    private final Integer reminderMinutesBefore;
    private final String status;
    private final LocalDateTime createdAt;

    private ScheduleResponse(Schedule schedule) {
        this.id = schedule.getId();
        this.coupleId = schedule.getCouple().getId();
        this.createdById = schedule.getCreatedBy().getId();
        this.createdByNickname = schedule.getCreatedBy().getNickname();
        this.title = schedule.getTitle();
        this.description = schedule.getDescription();
        this.startDateTime = schedule.getStartDateTime();
        this.endDateTime = schedule.getEndDateTime();
        this.location = schedule.getLocation();
        this.locationUrl = schedule.getLocationUrl();
        this.reminderMinutesBefore = schedule.getReminderMinutesBefore();
        this.status = schedule.getStatus().name();
        this.createdAt = schedule.getCreatedAt();
    }

    public static ScheduleResponse from(Schedule schedule) {
        return new ScheduleResponse(schedule);
    }
}
