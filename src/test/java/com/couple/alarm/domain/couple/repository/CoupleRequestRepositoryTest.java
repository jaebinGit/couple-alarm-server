package com.couple.alarm.domain.couple.repository;

import com.couple.alarm.domain.couple.entity.CoupleRequest;
import com.couple.alarm.domain.couple.entity.CoupleRequest.RequestStatus;
import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.domain.user.enums.Gender;
import com.couple.alarm.domain.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class CoupleRequestRepositoryTest {

    @Autowired
    private CoupleRequestRepository coupleRequestRepository;

    @Autowired
    private UserRepository userRepository;

    private User sender;
    private User receiver;
    private User thirdUser;

    @BeforeEach
    void setUp() {
        sender = userRepository.save(User.create("sender@test.com", "pw", "보내는이", Gender.MALE));
        receiver = userRepository.save(User.create("receiver@test.com", "pw", "받는이", Gender.FEMALE));
        thirdUser = userRepository.save(User.create("third@test.com", "pw", "제3자", Gender.MALE));
    }

    @Test
    @DisplayName("findBySenderIdAndStatus - PENDING 상태만 반환한다")
    void findBySenderIdAndStatus_shouldReturnOnlyPending() {
        CoupleRequest pending = coupleRequestRepository.save(CoupleRequest.create(sender, receiver));
        CoupleRequest accepted = coupleRequestRepository.save(
                CoupleRequest.create(sender, thirdUser).withStatus(RequestStatus.ACCEPTED));

        List<CoupleRequest> result = coupleRequestRepository.findBySenderIdAndStatus(
                sender.getId(), RequestStatus.PENDING);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(pending.getId());
    }

    @Test
    @DisplayName("findBySenderIdAndStatus - PENDING 요청이 없으면 빈 리스트")
    void findBySenderIdAndStatus_shouldReturnEmptyWhenNoPending() {
        coupleRequestRepository.save(
                CoupleRequest.create(sender, receiver).withStatus(RequestStatus.CANCELLED));

        List<CoupleRequest> result = coupleRequestRepository.findBySenderIdAndStatus(
                sender.getId(), RequestStatus.PENDING);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findByReceiverIdAndStatus - PENDING 상태만 반환한다")
    void findByReceiverIdAndStatus_shouldReturnOnlyPending() {
        coupleRequestRepository.save(CoupleRequest.create(sender, receiver));
        coupleRequestRepository.save(
                CoupleRequest.create(thirdUser, receiver).withStatus(RequestStatus.REJECTED));

        List<CoupleRequest> result = coupleRequestRepository.findByReceiverIdAndStatus(
                receiver.getId(), RequestStatus.PENDING);

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("cancelAllPending - 유저의 모든 PENDING 요청을 CANCELLED로 변경한다")
    void cancelAllPending_shouldCancelAllPendingRequests() {
        coupleRequestRepository.save(CoupleRequest.create(sender, receiver));
        coupleRequestRepository.save(CoupleRequest.create(thirdUser, sender));

        coupleRequestRepository.cancelAllPending(sender.getId());

        List<CoupleRequest> senderPending = coupleRequestRepository.findBySenderIdAndStatus(
                sender.getId(), RequestStatus.PENDING);
        List<CoupleRequest> receiverPending = coupleRequestRepository.findByReceiverIdAndStatus(
                sender.getId(), RequestStatus.PENDING);

        assertThat(senderPending).isEmpty();
        assertThat(receiverPending).isEmpty();
    }

    @Test
    @DisplayName("cancelAllPendingExcept - 특정 요청을 제외하고 CANCELLED로 변경한다")
    void cancelAllPendingExcept_shouldKeepExcludedRequest() {
        CoupleRequest keep = coupleRequestRepository.save(CoupleRequest.create(sender, receiver));
        CoupleRequest cancel = coupleRequestRepository.save(CoupleRequest.create(sender, thirdUser));

        coupleRequestRepository.cancelAllPendingExcept(sender.getId(), keep.getId());

        List<CoupleRequest> remaining = coupleRequestRepository.findBySenderIdAndStatus(
                sender.getId(), RequestStatus.PENDING);
        assertThat(remaining).hasSize(1);
        assertThat(remaining.get(0).getId()).isEqualTo(keep.getId());
    }

    @Test
    @DisplayName("existsBySenderIdAndReceiverIdAndStatus - 존재하면 true")
    void existsBySenderIdAndReceiverIdAndStatus_shouldReturnTrue() {
        coupleRequestRepository.save(CoupleRequest.create(sender, receiver));

        boolean exists = coupleRequestRepository.existsBySenderIdAndReceiverIdAndStatus(
                sender.getId(), receiver.getId(), RequestStatus.PENDING);

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("existsBySenderIdAndReceiverIdAndStatus - 다른 상태이면 false")
    void existsBySenderIdAndReceiverIdAndStatus_shouldReturnFalseForDifferentStatus() {
        coupleRequestRepository.save(
                CoupleRequest.create(sender, receiver).withStatus(RequestStatus.CANCELLED));

        boolean exists = coupleRequestRepository.existsBySenderIdAndReceiverIdAndStatus(
                sender.getId(), receiver.getId(), RequestStatus.PENDING);

        assertThat(exists).isFalse();
    }
}
