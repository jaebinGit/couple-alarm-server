package com.couple.alarm.domain.couple.entity;

import com.couple.alarm.domain.couple.entity.CoupleRequest.RequestStatus;
import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.support.TestEntityFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CoupleRequestTest {

    private User sender;
    private User receiver;

    @BeforeEach
    void setUp() {
        sender = TestEntityFactory.createUser(1L, "sender@test.com", "보내는이");
        receiver = TestEntityFactory.createUser(2L, "receiver@test.com", "받는이");
    }

    @Test
    @DisplayName("create - 커플 요청 생성 시 PENDING 상태이다")
    void create_shouldSetPendingStatus() {
        CoupleRequest request = CoupleRequest.create(sender, receiver);

        assertThat(request.getSender()).isEqualTo(sender);
        assertThat(request.getReceiver()).isEqualTo(receiver);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.PENDING);
    }

    @Test
    @DisplayName("withStatus - ACCEPTED로 변경된 새 객체를 반환한다")
    void withStatus_accepted_shouldReturnNewObjectWithAcceptedStatus() {
        CoupleRequest request = TestEntityFactory.createCoupleRequest(1L, sender, receiver);

        CoupleRequest accepted = request.withStatus(RequestStatus.ACCEPTED);

        assertThat(accepted.getId()).isEqualTo(1L);
        assertThat(accepted.getStatus()).isEqualTo(RequestStatus.ACCEPTED);
        assertThat(accepted.getSender()).isEqualTo(sender);
        assertThat(accepted.getReceiver()).isEqualTo(receiver);
    }

    @Test
    @DisplayName("withStatus - REJECTED로 변경할 수 있다")
    void withStatus_rejected_shouldWork() {
        CoupleRequest request = TestEntityFactory.createCoupleRequest(1L, sender, receiver);

        CoupleRequest rejected = request.withStatus(RequestStatus.REJECTED);

        assertThat(rejected.getStatus()).isEqualTo(RequestStatus.REJECTED);
    }

    @Test
    @DisplayName("withStatus - CANCELLED로 변경할 수 있다")
    void withStatus_cancelled_shouldWork() {
        CoupleRequest request = TestEntityFactory.createCoupleRequest(1L, sender, receiver);

        CoupleRequest cancelled = request.withStatus(RequestStatus.CANCELLED);

        assertThat(cancelled.getStatus()).isEqualTo(RequestStatus.CANCELLED);
    }
}
