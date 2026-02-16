package com.couple.alarm.domain.couple.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class SendCoupleRequest {

    @NotBlank(message = "커플 코드는 필수입니다.")
    private String receiverCoupleCode;
}
