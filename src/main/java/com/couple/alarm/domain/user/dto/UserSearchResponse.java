package com.couple.alarm.domain.user.dto;

import com.couple.alarm.domain.user.entity.User;
import lombok.Getter;

@Getter
public class UserSearchResponse {

    private final Long id;
    private final String nickname;
    private final String profileImageUrl;

    private UserSearchResponse(User user) {
        this.id = user.getId();
        this.nickname = user.getNickname();
        this.profileImageUrl = user.getProfileImageUrl();
    }

    public static UserSearchResponse from(User user) {
        return new UserSearchResponse(user);
    }
}
