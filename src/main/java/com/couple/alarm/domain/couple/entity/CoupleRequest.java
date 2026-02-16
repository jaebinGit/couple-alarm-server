package com.couple.alarm.domain.couple.entity;

import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.global.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "couple_requests")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CoupleRequest extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private RequestStatus status;

    public static CoupleRequest create(User sender, User receiver) {
        CoupleRequest request = new CoupleRequest();
        request.sender = sender;
        request.receiver = receiver;
        request.status = RequestStatus.PENDING;
        return request;
    }

    public CoupleRequest withStatus(RequestStatus newStatus) {
        CoupleRequest updated = new CoupleRequest();
        updated.id = this.id;
        updated.sender = this.sender;
        updated.receiver = this.receiver;
        updated.status = newStatus;
        return updated;
    }

    public enum RequestStatus {
        PENDING,
        ACCEPTED,
        REJECTED,
        CANCELLED
    }
}
