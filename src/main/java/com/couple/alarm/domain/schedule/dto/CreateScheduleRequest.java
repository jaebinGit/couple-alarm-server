package com.couple.alarm.domain.schedule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class CreateScheduleRequest {

    @NotBlank(message = "일정 제목은 필수입니다.")
    @Size(max = 100, message = "제목은 100자 이하여야 합니다.")
    private String title;

    @Size(max = 1000, message = "설명은 1000자 이하여야 합니다.")
    private String description;

    @NotNull(message = "시작 날짜/시간은 필수입니다.")
    private LocalDateTime startDateTime;

    private LocalDateTime endDateTime;

    @Size(max = 200, message = "장소는 200자 이하여야 합니다.")
    private String location;

    @Size(max = 512)
    private String locationUrl;

    private Integer reminderMinutesBefore;
}
