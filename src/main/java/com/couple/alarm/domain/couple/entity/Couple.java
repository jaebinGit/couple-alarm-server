package com.couple.alarm.domain.couple.entity;

import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.global.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "couples")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Couple extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user1_id", nullable = false)
    private User user1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user2_id", nullable = false)
    private User user2;

    private LocalDate anniversaryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private CoupleStatus status;

    public static Couple create(User user1, User user2) {
        Couple couple = new Couple();
        couple.user1 = user1;
        couple.user2 = user2;
        couple.anniversaryDate = LocalDate.now();
        couple.status = CoupleStatus.ACTIVE;
        return couple;
    }

    public User getPartner(Long userId) {
        if (user1.getId().equals(userId)) {
            return user2;
        }
        return user1;
    }

    public boolean isMember(Long userId) {
        return user1.getId().equals(userId) || user2.getId().equals(userId);
    }

    public Couple withAnniversaryDate(LocalDate anniversaryDate) {
        Couple updated = new Couple();
        updated.id = this.id;
        updated.user1 = this.user1;
        updated.user2 = this.user2;
        updated.anniversaryDate = anniversaryDate;
        updated.status = this.status;
        return updated;
    }

    public Couple disconnect() {
        Couple updated = new Couple();
        updated.id = this.id;
        updated.user1 = this.user1;
        updated.user2 = this.user2;
        updated.anniversaryDate = this.anniversaryDate;
        updated.status = CoupleStatus.DISCONNECTED;
        return updated;
    }

    public Couple reactivate() {
        Couple updated = new Couple();
        updated.id = this.id;
        updated.user1 = this.user1;
        updated.user2 = this.user2;
        updated.anniversaryDate = LocalDate.now();
        updated.status = CoupleStatus.ACTIVE;
        return updated;
    }

    public enum CoupleStatus {
        ACTIVE,
        DISCONNECTED
    }
}
