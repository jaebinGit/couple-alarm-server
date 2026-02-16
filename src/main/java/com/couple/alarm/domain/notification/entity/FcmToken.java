package com.couple.alarm.domain.notification.entity;

import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.global.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "fcm_tokens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FcmToken extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 512)
    private String token;

    @Column(length = 50)
    private String deviceType;

    public static FcmToken create(User user, String token, String deviceType) {
        FcmToken fcmToken = new FcmToken();
        fcmToken.user = user;
        fcmToken.token = token;
        fcmToken.deviceType = deviceType;
        return fcmToken;
    }

    public FcmToken withToken(String newToken) {
        FcmToken updated = new FcmToken();
        updated.id = this.id;
        updated.user = this.user;
        updated.token = newToken;
        updated.deviceType = this.deviceType;
        return updated;
    }
}
