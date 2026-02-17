package com.couple.alarm.domain.couple.service;

import com.couple.alarm.domain.couple.dto.CoupleResponse;
import com.couple.alarm.domain.couple.entity.Couple;
import com.couple.alarm.domain.couple.entity.Couple.CoupleStatus;
import com.couple.alarm.domain.couple.repository.CoupleRepository;
import com.couple.alarm.domain.couple.repository.CoupleRequestRepository;
import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.global.exception.BusinessException;
import com.couple.alarm.global.exception.ErrorCode;
import com.couple.alarm.support.TestEntityFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CoupleServiceTest {

    @Mock
    private CoupleRepository coupleRepository;

    @Mock
    private CoupleRequestRepository coupleRequestRepository;

    @InjectMocks
    private CoupleService coupleService;

    private User user1;
    private User user2;
    private Couple couple;

    @BeforeEach
    void setUp() {
        user1 = TestEntityFactory.createUser(1L, "user1@test.com", "유저1");
        user2 = TestEntityFactory.createUser(2L, "user2@test.com", "유저2");
        couple = TestEntityFactory.createCouple(10L, user1, user2);
    }

    @Test
    @DisplayName("getMyCouple - 활성 커플 조회 성공")
    void getMyCouple_shouldReturnCoupleResponse() {
        when(coupleRepository.findActiveByUserId(1L)).thenReturn(Optional.of(couple));

        CoupleResponse response = coupleService.getMyCouple(1L);

        assertThat(response).isNotNull();
        verify(coupleRepository).findActiveByUserId(1L);
    }

    @Test
    @DisplayName("getMyCouple - 커플이 없으면 예외 발생")
    void getMyCouple_notFound_shouldThrow() {
        when(coupleRepository.findActiveByUserId(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> coupleService.getMyCouple(1L))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.COUPLE_NOT_FOUND);
    }

    @Test
    @DisplayName("disconnect - 커플 상태를 DISCONNECTED로 변경한다")
    void disconnect_shouldSaveDisconnectedCouple() {
        when(coupleRepository.findActiveByUserId(1L)).thenReturn(Optional.of(couple));
        when(coupleRepository.save(any(Couple.class))).thenAnswer(i -> i.getArgument(0));

        coupleService.disconnect(1L);

        verify(coupleRepository).save(argThat(c ->
                c.getStatus() == CoupleStatus.DISCONNECTED));
    }

    @Test
    @DisplayName("disconnect - 양쪽 유저의 PENDING 요청을 모두 취소한다")
    void disconnect_shouldCancelAllPendingRequestsForBothUsers() {
        when(coupleRepository.findActiveByUserId(1L)).thenReturn(Optional.of(couple));
        when(coupleRepository.save(any(Couple.class))).thenAnswer(i -> i.getArgument(0));

        coupleService.disconnect(1L);

        verify(coupleRequestRepository).cancelAllPending(eq(1L));
        verify(coupleRequestRepository).cancelAllPending(eq(2L));
    }

    @Test
    @DisplayName("disconnect - 커플이 없으면 예외 발생")
    void disconnect_notFound_shouldThrow() {
        when(coupleRepository.findActiveByUserId(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> coupleService.disconnect(1L))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.COUPLE_NOT_FOUND);

        verify(coupleRequestRepository, never()).cancelAllPending(any());
    }
}
