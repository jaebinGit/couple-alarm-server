package com.couple.alarm.domain.couple.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class UpdateAnniversaryRequest {

    @NotNull(message = "기념일 날짜는 필수입니다.")
    private LocalDate anniversaryDate;
}
