package com.couple.alarm.domain.user.dto;

import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.domain.user.enums.Gender;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class UserProfileResponse {

    private final Long id;
    private final String email;
    private final String nickname;
    private final String phone;
    private final String profileImageUrl;
    private final Gender gender;
    private final LocalDate birthday;
    private final String coupleCode;

    private UserProfileResponse(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.nickname = user.getNickname();
        this.phone = user.getPhone();
        this.profileImageUrl = user.getProfileImageUrl();
        this.gender = user.getGender();
        this.birthday = user.getBirthday();
        this.coupleCode = user.getCoupleCode();
    }

    public static UserProfileResponse from(User user) {
        return new UserProfileResponse(user);
    }
}
