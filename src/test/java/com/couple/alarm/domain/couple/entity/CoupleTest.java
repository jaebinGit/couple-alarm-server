package com.couple.alarm.domain.couple.entity;

import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.support.TestEntityFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class CoupleTest {

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        user1 = TestEntityFactory.createUser(1L, "user1@test.com", "유저1");
        user2 = TestEntityFactory.createUser(2L, "user2@test.com", "유저2");
    }

    @Test
    @DisplayName("create - 커플 생성 시 ACTIVE 상태이고 오늘 기념일이다")
    void create_shouldSetActiveStatusAndTodayAnniversary() {
        Couple couple = Couple.create(user1, user2);

        assertThat(couple.getUser1()).isEqualTo(user1);
        assertThat(couple.getUser2()).isEqualTo(user2);
        assertThat(couple.getStatus()).isEqualTo(Couple.CoupleStatus.ACTIVE);
        assertThat(couple.getAnniversaryDate()).isEqualTo(LocalDate.now());
    }

    @Test
    @DisplayName("disconnect - 상태가 DISCONNECTED로 변경된다")
    void disconnect_shouldChangeStatusToDisconnected() {
        Couple couple = TestEntityFactory.createCouple(1L, user1, user2);

        Couple disconnected = couple.disconnect();

        assertThat(disconnected.getId()).isEqualTo(1L);
        assertThat(disconnected.getStatus()).isEqualTo(Couple.CoupleStatus.DISCONNECTED);
        assertThat(disconnected.getUser1()).isEqualTo(user1);
        assertThat(disconnected.getUser2()).isEqualTo(user2);
    }

    @Test
    @DisplayName("reactivate - DISCONNECTED 커플이 ACTIVE로 복원되고 기념일이 오늘로 갱신된다")
    void reactivate_shouldSetActiveAndResetAnniversary() {
        Couple couple = TestEntityFactory.createCouple(1L, user1, user2);
        Couple disconnected = couple.disconnect();

        Couple reactivated = disconnected.reactivate();

        assertThat(reactivated.getId()).isEqualTo(1L);
        assertThat(reactivated.getStatus()).isEqualTo(Couple.CoupleStatus.ACTIVE);
        assertThat(reactivated.getAnniversaryDate()).isEqualTo(LocalDate.now());
    }

    @Test
    @DisplayName("getPartner - user1로 조회하면 user2를 반환한다")
    void getPartner_fromUser1_shouldReturnUser2() {
        Couple couple = Couple.create(user1, user2);

        assertThat(couple.getPartner(1L)).isEqualTo(user2);
    }

    @Test
    @DisplayName("getPartner - user2로 조회하면 user1을 반환한다")
    void getPartner_fromUser2_shouldReturnUser1() {
        Couple couple = Couple.create(user1, user2);

        assertThat(couple.getPartner(2L)).isEqualTo(user1);
    }

    @Test
    @DisplayName("isMember - 커플 멤버이면 true를 반환한다")
    void isMember_shouldReturnTrueForMembers() {
        Couple couple = Couple.create(user1, user2);

        assertThat(couple.isMember(1L)).isTrue();
        assertThat(couple.isMember(2L)).isTrue();
        assertThat(couple.isMember(3L)).isFalse();
    }

    @Test
    @DisplayName("withAnniversaryDate - 기념일이 변경된 새 객체를 반환한다")
    void withAnniversaryDate_shouldReturnUpdatedCouple() {
        Couple couple = TestEntityFactory.createCouple(1L, user1, user2);
        LocalDate newDate = LocalDate.of(2024, 1, 1);

        Couple updated = couple.withAnniversaryDate(newDate);

        assertThat(updated.getId()).isEqualTo(1L);
        assertThat(updated.getAnniversaryDate()).isEqualTo(newDate);
        assertThat(updated.getStatus()).isEqualTo(Couple.CoupleStatus.ACTIVE);
    }
}
