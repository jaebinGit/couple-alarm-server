package com.couple.alarm.domain.couple.service;

import com.couple.alarm.domain.couple.dto.CoupleResponse;
import com.couple.alarm.domain.couple.dto.UpdateAnniversaryRequest;
import com.couple.alarm.domain.couple.entity.Couple;
import com.couple.alarm.domain.couple.repository.CoupleRepository;
import com.couple.alarm.domain.couple.repository.CoupleRequestRepository;
import com.couple.alarm.global.exception.BusinessException;
import com.couple.alarm.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CoupleService {

    private final CoupleRepository coupleRepository;
    private final CoupleRequestRepository coupleRequestRepository;

    public CoupleResponse getMyCouple(Long userId) {
        Couple couple = findActiveCoupleByUserId(userId);
        return CoupleResponse.of(couple, userId);
    }

    @Transactional
    public CoupleResponse updateAnniversary(Long userId, UpdateAnniversaryRequest request) {
        Couple couple = findActiveCoupleByUserId(userId);
        Couple updated = couple.withAnniversaryDate(request.getAnniversaryDate());
        Couple saved = coupleRepository.save(updated);
        return CoupleResponse.of(saved, userId);
    }

    @Transactional
    public void disconnect(Long userId) {
        Couple couple = findActiveCoupleByUserId(userId);
        Couple disconnected = couple.disconnect();
        coupleRepository.save(disconnected);

        // Cancel all PENDING couple requests for both users.
        coupleRequestRepository.cancelAllPending(couple.getUser1().getId());
        coupleRequestRepository.cancelAllPending(couple.getUser2().getId());
    }

    public Couple findActiveCoupleByUserId(Long userId) {
        return coupleRepository.findActiveByUserId(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COUPLE_NOT_FOUND));
    }
}
