package com.couple.alarm.domain.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class ProfileImageConfirmRequest {

    @NotBlank(message = "이미지 URL은 필수입니다.")
    private String imageUrl;
}
