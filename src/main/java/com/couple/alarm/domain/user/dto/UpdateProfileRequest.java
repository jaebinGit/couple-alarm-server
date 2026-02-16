package com.couple.alarm.domain.user.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class UpdateProfileRequest {

    @Size(min = 2, max = 30, message = "닉네임은 2~30자여야 합니다.")
    private String nickname;

    @Size(max = 15, message = "전화번호는 15자 이하여야 합니다.")
    private String phone;

    private String profileImageUrl;

    private LocalDate birthday;
}
