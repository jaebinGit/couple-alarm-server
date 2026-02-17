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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CoupleRequestService {

    private final CoupleRequestRepository coupleRequestRepository;
    private final CoupleRepository coupleRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public CoupleRequestResponse send(Long senderId, SendCoupleRequest request) {
        User sender = findUser(senderId);
        User receiver = userRepository.findByCoupleCode(request.getReceiverCoupleCode())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        validateCoupleRequest(senderId, receiver.getId());

        CoupleRequest coupleRequest = CoupleRequest.create(sender, receiver);
        CoupleRequest saved = coupleRequestRepository.save(coupleRequest);

        notificationService.notifyCoupleRequestReceived(saved);

        return CoupleRequestResponse.from(saved);
    }

    public List<CoupleRequestResponse> getReceivedRequests(Long userId) {
        return coupleRequestRepository.findByReceiverIdAndStatus(userId, RequestStatus.PENDING)
                .stream()
                .map(CoupleRequestResponse::from)
                .toList();
    }

    public List<CoupleRequestResponse> getSentRequests(Long userId) {
        return coupleRequestRepository.findBySenderIdAndStatus(userId, RequestStatus.PENDING)
                .stream()
                .map(CoupleRequestResponse::from)
                .toList();
    }

    @Transactional
    public CoupleRequestResponse accept(Long userId, Long requestId) {
        CoupleRequest coupleRequest = findCoupleRequest(requestId);

        if (!coupleRequest.getReceiver().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.NOT_COUPLE_REQUEST_RECEIVER);
        }

        CoupleRequest accepted = coupleRequest.withStatus(RequestStatus.ACCEPTED);
        coupleRequestRepository.save(accepted);

        Long senderId = coupleRequest.getSender().getId();
        Long receiverId = coupleRequest.getReceiver().getId();

        // Reactivate existing DISCONNECTED couple if found; otherwise create a new couple.
        Optional<Couple> existingCouple = coupleRepository.findDisconnectedByUserIds(senderId, receiverId);
        if (existingCouple.isPresent()) {
            coupleRepository.save(existingCouple.get().reactivate());
        } else {
            Couple couple = Couple.create(coupleRequest.getSender(), coupleRequest.getReceiver());
            coupleRepository.save(couple);
        }

        coupleRequestRepository.cancelAllPendingExcept(coupleRequest.getSender().getId(), requestId);
        coupleRequestRepository.cancelAllPendingExcept(coupleRequest.getReceiver().getId(), requestId);

        notificationService.notifyCoupleRequestAccepted(coupleRequest);

        return CoupleRequestResponse.from(accepted);
    }

    @Transactional
    public CoupleRequestResponse reject(Long userId, Long requestId) {
        CoupleRequest coupleRequest = findCoupleRequest(requestId);

        if (!coupleRequest.getReceiver().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.NOT_COUPLE_REQUEST_RECEIVER);
        }

        CoupleRequest rejected = coupleRequest.withStatus(RequestStatus.REJECTED);
        CoupleRequest saved = coupleRequestRepository.save(rejected);
        return CoupleRequestResponse.from(saved);
    }

    @Transactional
    public void cancel(Long userId, Long requestId) {
        CoupleRequest coupleRequest = findCoupleRequest(requestId);

        if (!coupleRequest.getSender().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.NOT_COUPLE_REQUEST_SENDER);
        }

        CoupleRequest cancelled = coupleRequest.withStatus(RequestStatus.CANCELLED);
        coupleRequestRepository.save(cancelled);
    }

    private void validateCoupleRequest(Long senderId, Long receiverId) {
        if (senderId.equals(receiverId)) {
            throw new BusinessException(ErrorCode.SELF_COUPLE_REQUEST);
        }

        if (coupleRepository.existsActiveByUserId(senderId)) {
            throw new BusinessException(ErrorCode.ALREADY_COUPLED);
        }

        if (coupleRepository.existsActiveByUserId(receiverId)) {
            throw new BusinessException(ErrorCode.ALREADY_COUPLED);
        }

        if (coupleRequestRepository.existsBySenderIdAndReceiverIdAndStatus(
                senderId, receiverId, RequestStatus.PENDING)) {
            throw new BusinessException(ErrorCode.DUPLICATE_COUPLE_REQUEST);
        }
    }

    private CoupleRequest findCoupleRequest(Long requestId) {
        return coupleRequestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COUPLE_REQUEST_NOT_FOUND));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }
}
