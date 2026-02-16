package com.couple.alarm.domain.couple.dto;

import com.couple.alarm.domain.couple.entity.CoupleRequest;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class CoupleRequestResponse {

    private final Long id;
    private final Long senderId;
    private final String senderNickname;
    private final Long receiverId;
    private final String receiverNickname;
    private final String status;
    private final LocalDateTime createdAt;

    private CoupleRequestResponse(CoupleRequest request) {
        this.id = request.getId();
        this.senderId = request.getSender().getId();
        this.senderNickname = request.getSender().getNickname();
        this.receiverId = request.getReceiver().getId();
        this.receiverNickname = request.getReceiver().getNickname();
        this.status = request.getStatus().name();
        this.createdAt = request.getCreatedAt();
    }

    public static CoupleRequestResponse from(CoupleRequest request) {
        return new CoupleRequestResponse(request);
    }
}
