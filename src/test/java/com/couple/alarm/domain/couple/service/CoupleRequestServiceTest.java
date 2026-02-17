package com.couple.alarm.domain.couple.service;

import com.couple.alarm.domain.couple.dto.CoupleRequestResponse;
import com.couple.alarm.domain.couple.dto.SendCoupleRequest;
import com.couple.alarm.domain.couple.entity.Couple;
import com.couple.alarm.domain.couple.entity.CoupleRequest;
import com.couple.alarm.domain.couple.entity.CoupleRequest.RequestStatus;
import com.couple.alarm.domain.couple.repository.CoupleRepository;
import com.couple.alarm.domain.couple.repository.CoupleRequestRepository;
import com.couple.alarm.domain.notification.service.NotificationService;
import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.domain.user.repository.UserRepository;
import com.couple.alarm.global.exception.BusinessException;
import com.couple.alarm.global.exception.ErrorCode;
import com.couple.alarm.support.TestEntityFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CoupleRequestServiceTest {

    @Mock
    private CoupleRequestRepository coupleRequestRepository;

    @Mock
    private CoupleRepository coupleRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private CoupleRequestService coupleRequestService;

    private User sender;
    private User receiver;

    @BeforeEach
    void setUp() {
        sender = TestEntityFactory.createUser(1L, "sender@test.com", "보내는이");
        receiver = TestEntityFactory.createUser(2L, "receiver@test.com", "받는이");
    }

    @Nested
    @DisplayName("getSentRequests")
    class GetSentRequests {

        @Test
        @DisplayName("PENDING 상태의 보낸 요청만 반환한다")
        void shouldReturnOnlyPendingRequests() {
            CoupleRequest pendingRequest = TestEntityFactory.createCoupleRequest(1L, sender, receiver);
            when(coupleRequestRepository.findBySenderIdAndStatus(1L, RequestStatus.PENDING))
                    .thenReturn(List.of(pendingRequest));

            List<CoupleRequestResponse> result = coupleRequestService.getSentRequests(1L);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getStatus()).isEqualTo("PENDING");
            verify(coupleRequestRepository).findBySenderIdAndStatus(1L, RequestStatus.PENDING);
        }

        @Test
        @DisplayName("PENDING 요청이 없으면 빈 리스트를 반환한다")
        void shouldReturnEmptyListWhenNoPendingRequests() {
            when(coupleRequestRepository.findBySenderIdAndStatus(1L, RequestStatus.PENDING))
                    .thenReturn(List.of());

            List<CoupleRequestResponse> result = coupleRequestService.getSentRequests(1L);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("accept")
    class Accept {

        @Test
        @DisplayName("커플 요청 수락 시 새 커플을 생성한다")
        void shouldCreateNewCouple() {
            CoupleRequest request = TestEntityFactory.createCoupleRequest(1L, sender, receiver);
            when(coupleRequestRepository.findById(1L)).thenReturn(Optional.of(request));
            when(coupleRequestRepository.save(any())).thenAnswer(i -> i.getArgument(0));
            when(coupleRepository.findDisconnectedByUserIds(1L, 2L)).thenReturn(Optional.empty());
            when(coupleRepository.save(any(Couple.class))).thenAnswer(i -> i.getArgument(0));

            coupleRequestService.accept(2L, 1L);

            verify(coupleRepository).save(argThat(c ->
                    c.getStatus() == Couple.CoupleStatus.ACTIVE));
        }

        @Test
        @DisplayName("기존 DISCONNECTED 커플이 있으면 재활성화한다 (버그 수정 검증)")
        void shouldReactivateDisconnectedCouple() {
            CoupleRequest request = TestEntityFactory.createCoupleRequest(1L, sender, receiver);
            Couple disconnected = TestEntityFactory.createCouple(10L, sender, receiver).disconnect();

            when(coupleRequestRepository.findById(1L)).thenReturn(Optional.of(request));
            when(coupleRequestRepository.save(any())).thenAnswer(i -> i.getArgument(0));
            when(coupleRepository.findDisconnectedByUserIds(1L, 2L)).thenReturn(Optional.of(disconnected));
            when(coupleRepository.save(any(Couple.class))).thenAnswer(i -> i.getArgument(0));

            coupleRequestService.accept(2L, 1L);

            verify(coupleRepository).save(argThat(c ->
                    c.getId().equals(10L) && c.getStatus() == Couple.CoupleStatus.ACTIVE));
        }

        @Test
        @DisplayName("수락 시 다른 PENDING 요청을 모두 취소한다")
        void shouldCancelAllOtherPendingRequests() {
            CoupleRequest request = TestEntityFactory.createCoupleRequest(1L, sender, receiver);
            when(coupleRequestRepository.findById(1L)).thenReturn(Optional.of(request));
            when(coupleRequestRepository.save(any())).thenAnswer(i -> i.getArgument(0));
            when(coupleRepository.findDisconnectedByUserIds(anyLong(), anyLong())).thenReturn(Optional.empty());
            when(coupleRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            coupleRequestService.accept(2L, 1L);

            verify(coupleRequestRepository).cancelAllPendingExcept(1L, 1L);
            verify(coupleRequestRepository).cancelAllPendingExcept(2L, 1L);
        }

        @Test
        @DisplayName("수신자가 아닌 유저가 수락하면 예외 발생")
        void shouldThrowWhenNotReceiver() {
            CoupleRequest request = TestEntityFactory.createCoupleRequest(1L, sender, receiver);
            when(coupleRequestRepository.findById(1L)).thenReturn(Optional.of(request));

            assertThatThrownBy(() -> coupleRequestService.accept(1L, 1L))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.NOT_COUPLE_REQUEST_RECEIVER);
        }

        @Test
        @DisplayName("존재하지 않는 요청이면 예외 발생")
        void shouldThrowWhenRequestNotFound() {
            when(coupleRequestRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> coupleRequestService.accept(2L, 999L))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.COUPLE_REQUEST_NOT_FOUND);
        }
    }

    @Nested
    @DisplayName("send")
    class Send {

        @Test
        @DisplayName("커플 요청 전송 성공")
        void shouldSendRequest() {
            SendCoupleRequest sendRequest = new SendCoupleRequest();
            setField(sendRequest, "receiverCoupleCode", "ABCD1234");

            when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
            when(userRepository.findByCoupleCode("ABCD1234")).thenReturn(Optional.of(receiver));
            when(coupleRepository.existsActiveByUserId(anyLong())).thenReturn(false);
            when(coupleRequestRepository.existsBySenderIdAndReceiverIdAndStatus(
                    anyLong(), anyLong(), any())).thenReturn(false);
            when(coupleRequestRepository.save(any())).thenAnswer(i -> {
                CoupleRequest saved = i.getArgument(0);
                return TestEntityFactory.createCoupleRequest(1L, saved.getSender(), saved.getReceiver());
            });

            CoupleRequestResponse result = coupleRequestService.send(1L, sendRequest);

            assertThat(result).isNotNull();
            verify(notificationService).notifyCoupleRequestReceived(any());
        }

        @Test
        @DisplayName("자기 자신에게 요청하면 예외 발생")
        void shouldThrowWhenSelfRequest() {
            SendCoupleRequest sendRequest = new SendCoupleRequest();
            setField(sendRequest, "receiverCoupleCode", "SELF1234");

            when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
            when(userRepository.findByCoupleCode("SELF1234")).thenReturn(Optional.of(sender));

            assertThatThrownBy(() -> coupleRequestService.send(1L, sendRequest))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.SELF_COUPLE_REQUEST);
        }

        @Test
        @DisplayName("이미 커플인 유저가 요청하면 예외 발생")
        void shouldThrowWhenAlreadyCoupled() {
            SendCoupleRequest sendRequest = new SendCoupleRequest();
            setField(sendRequest, "receiverCoupleCode", "ABCD1234");

            when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
            when(userRepository.findByCoupleCode("ABCD1234")).thenReturn(Optional.of(receiver));
            when(coupleRepository.existsActiveByUserId(1L)).thenReturn(true);

            assertThatThrownBy(() -> coupleRequestService.send(1L, sendRequest))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ALREADY_COUPLED);
        }

        @Test
        @DisplayName("중복 요청이면 예외 발생")
        void shouldThrowWhenDuplicateRequest() {
            SendCoupleRequest sendRequest = new SendCoupleRequest();
            setField(sendRequest, "receiverCoupleCode", "ABCD1234");

            when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
            when(userRepository.findByCoupleCode("ABCD1234")).thenReturn(Optional.of(receiver));
            when(coupleRepository.existsActiveByUserId(anyLong())).thenReturn(false);
            when(coupleRequestRepository.existsBySenderIdAndReceiverIdAndStatus(
                    1L, 2L, RequestStatus.PENDING)).thenReturn(true);

            assertThatThrownBy(() -> coupleRequestService.send(1L, sendRequest))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.DUPLICATE_COUPLE_REQUEST);
        }
    }

    @Nested
    @DisplayName("reject")
    class Reject {

        @Test
        @DisplayName("커플 요청 거절 성공")
        void shouldRejectRequest() {
            CoupleRequest request = TestEntityFactory.createCoupleRequest(1L, sender, receiver);
            when(coupleRequestRepository.findById(1L)).thenReturn(Optional.of(request));
            when(coupleRequestRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            CoupleRequestResponse result = coupleRequestService.reject(2L, 1L);

            assertThat(result.getStatus()).isEqualTo("REJECTED");
        }

        @Test
        @DisplayName("수신자가 아닌 유저가 거절하면 예외 발생")
        void shouldThrowWhenNotReceiver() {
            CoupleRequest request = TestEntityFactory.createCoupleRequest(1L, sender, receiver);
            when(coupleRequestRepository.findById(1L)).thenReturn(Optional.of(request));

            assertThatThrownBy(() -> coupleRequestService.reject(1L, 1L))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.NOT_COUPLE_REQUEST_RECEIVER);
        }
    }

    @Nested
    @DisplayName("cancel")
    class Cancel {

        @Test
        @DisplayName("커플 요청 취소 성공")
        void shouldCancelRequest() {
            CoupleRequest request = TestEntityFactory.createCoupleRequest(1L, sender, receiver);
            when(coupleRequestRepository.findById(1L)).thenReturn(Optional.of(request));
            when(coupleRequestRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            coupleRequestService.cancel(1L, 1L);

            verify(coupleRequestRepository).save(argThat(r ->
                    r.getStatus() == RequestStatus.CANCELLED));
        }

        @Test
        @DisplayName("발신자가 아닌 유저가 취소하면 예외 발생")
        void shouldThrowWhenNotSender() {
            CoupleRequest request = TestEntityFactory.createCoupleRequest(1L, sender, receiver);
            when(coupleRequestRepository.findById(1L)).thenReturn(Optional.of(request));

            assertThatThrownBy(() -> coupleRequestService.cancel(2L, 1L))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.NOT_COUPLE_REQUEST_SENDER);
        }
    }

    private void setField(Object obj, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(obj, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
