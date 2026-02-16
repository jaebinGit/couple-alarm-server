package com.couple.alarm.domain.notification.service;

import com.couple.alarm.domain.couple.entity.CoupleRequest;
import com.couple.alarm.domain.notification.dto.NotificationResponse;
import com.couple.alarm.domain.notification.entity.Notification;
import com.couple.alarm.domain.notification.entity.Notification.NotificationType;
import com.couple.alarm.domain.notification.repository.NotificationRepository;
import com.couple.alarm.domain.schedule.entity.Schedule;
import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.global.exception.BusinessException;
import com.couple.alarm.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final FcmService fcmService;

    @Transactional
    public void notifyCoupleRequestReceived(CoupleRequest request) {
        User receiver = request.getReceiver();
        String title = "커플 신청";
        String body = request.getSender().getNickname() + "님이 커플 신청을 보냈습니다.";

        Notification notification = Notification.create(
                receiver, NotificationType.COUPLE_REQUEST_RECEIVED,
                title, body, request.getId(), "COUPLE_REQUEST"
        );
        notificationRepository.save(notification);

        fcmService.sendToUser(receiver.getId(), title, body,
                Map.of("type", NotificationType.COUPLE_REQUEST_RECEIVED.name(),
                        "referenceId", String.valueOf(request.getId())));
    }

    @Transactional
    public void notifyCoupleRequestAccepted(CoupleRequest request) {
        User sender = request.getSender();
        String title = "커플 수락";
        String body = request.getReceiver().getNickname() + "님이 커플 신청을 수락했습니다.";

        Notification notification = Notification.create(
                sender, NotificationType.COUPLE_REQUEST_ACCEPTED,
                title, body, request.getId(), "COUPLE_REQUEST"
        );
        notificationRepository.save(notification);

        fcmService.sendToUser(sender.getId(), title, body,
                Map.of("type", NotificationType.COUPLE_REQUEST_ACCEPTED.name(),
                        "referenceId", String.valueOf(request.getId())));
    }

    @Transactional
    public void notifyScheduleCreated(Schedule schedule, User partner) {
        String title = "새로운 일정";
        String body = schedule.getCreatedBy().getNickname() + "님이 '" + schedule.getTitle() + "' 일정을 등록했습니다.";

        Notification notification = Notification.create(
                partner, NotificationType.SCHEDULE_CREATED,
                title, body, schedule.getId(), "SCHEDULE"
        );
        notificationRepository.save(notification);

        fcmService.sendToUser(partner.getId(), title, body,
                Map.of("type", NotificationType.SCHEDULE_CREATED.name(),
                        "referenceId", String.valueOf(schedule.getId())));
    }

    @Transactional
    public void notifyScheduleReminder(Schedule schedule, User partner) {
        String title = "일정 알림";
        String body = "'" + schedule.getTitle() + "' 일정이 곧 시작됩니다.";

        Notification notification = Notification.create(
                partner, NotificationType.SCHEDULE_REMINDER,
                title, body, schedule.getId(), "SCHEDULE"
        );
        notificationRepository.save(notification);

        fcmService.sendToUser(partner.getId(), title, body,
                Map.of("type", NotificationType.SCHEDULE_REMINDER.name(),
                        "referenceId", String.valueOf(schedule.getId())));
    }

    public Page<NotificationResponse> getNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId, pageable)
                .map(NotificationResponse::from);
    }

    @Transactional
    public void markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOTIFICATION_NOT_FOUND));

        if (!notification.getRecipient().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        Notification read = notification.markAsRead();
        notificationRepository.save(read);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsRead(userId);
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByRecipientIdAndIsReadFalse(userId);
    }
}
