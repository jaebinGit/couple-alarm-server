package com.couple.alarm.domain.user.dto;

import lombok.Getter;

@Getter
public class PresignedUrlResponse {

    private final String presignedUrl;
    private final String key;
    private final String publicUrl;

    private PresignedUrlResponse(String presignedUrl, String key, String publicUrl) {
        this.presignedUrl = presignedUrl;
        this.key = key;
        this.publicUrl = publicUrl;
    }

    public static PresignedUrlResponse of(String presignedUrl, String key, String publicUrl) {
        return new PresignedUrlResponse(presignedUrl, key, publicUrl);
    }
}
