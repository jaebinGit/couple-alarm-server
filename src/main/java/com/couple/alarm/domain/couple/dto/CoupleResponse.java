package com.couple.alarm.domain.couple.dto;

import com.couple.alarm.domain.couple.entity.Couple;
import com.couple.alarm.domain.user.entity.User;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class CoupleResponse {

    private final Long coupleId;
    private final Long partnerId;
    private final String partnerNickname;
    private final String partnerProfileImageUrl;
    private final LocalDate anniversaryDate;
    private final String status;

    private CoupleResponse(Couple couple, User partner) {
        this.coupleId = couple.getId();
        this.partnerId = partner.getId();
        this.partnerNickname = partner.getNickname();
        this.partnerProfileImageUrl = partner.getProfileImageUrl();
        this.anniversaryDate = couple.getAnniversaryDate();
        this.status = couple.getStatus().name();
    }

    public static CoupleResponse of(Couple couple, Long currentUserId) {
        User partner = couple.getPartner(currentUserId);
        return new CoupleResponse(couple, partner);
    }
}
