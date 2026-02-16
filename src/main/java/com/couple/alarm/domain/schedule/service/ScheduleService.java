package com.couple.alarm.domain.schedule.service;

import com.couple.alarm.domain.couple.entity.Couple;
import com.couple.alarm.domain.couple.service.CoupleService;
import com.couple.alarm.domain.notification.service.NotificationService;
import com.couple.alarm.domain.schedule.dto.CreateScheduleRequest;
import com.couple.alarm.domain.schedule.dto.ScheduleResponse;
import com.couple.alarm.domain.schedule.dto.UpdateScheduleRequest;
import com.couple.alarm.domain.schedule.entity.Schedule;
import com.couple.alarm.domain.schedule.repository.ScheduleRepository;
import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.domain.user.service.UserService;
import com.couple.alarm.global.exception.BusinessException;
import com.couple.alarm.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final CoupleService coupleService;
    private final UserService userService;
    private final NotificationService notificationService;

    @Transactional
    public ScheduleResponse create(Long userId, CreateScheduleRequest request) {
        if (request.getStartDateTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.SCHEDULE_IN_PAST);
        }

        Couple couple = coupleService.findActiveCoupleByUserId(userId);
        User creator = userService.findUserById(userId);

        Schedule schedule = Schedule.create(
                couple, creator,
                request.getTitle(), request.getDescription(),
                request.getStartDateTime(), request.getEndDateTime(),
                request.getLocation(), request.getLocationUrl(),
                request.getReminderMinutesBefore()
        );

        Schedule saved = scheduleRepository.save(schedule);

        User partner = couple.getPartner(userId);
        notificationService.notifyScheduleCreated(saved, partner);

        return ScheduleResponse.from(saved);
    }

    public List<ScheduleResponse> getByMonth(Long userId, int year, int month) {
        Couple couple = coupleService.findActiveCoupleByUserId(userId);
        return scheduleRepository.findByCoupleIdAndMonth(couple.getId(), year, month)
                .stream()
                .map(ScheduleResponse::from)
                .toList();
    }

    public ScheduleResponse getById(Long userId, Long scheduleId) {
        Schedule schedule = findScheduleAndValidate(userId, scheduleId);
        return ScheduleResponse.from(schedule);
    }

    @Transactional
    public ScheduleResponse update(Long userId, Long scheduleId, UpdateScheduleRequest request) {
        Schedule schedule = findScheduleAndValidate(userId, scheduleId);

        Schedule updated = schedule.update(
                request.getTitle(), request.getDescription(),
                request.getStartDateTime(), request.getEndDateTime(),
                request.getLocation(), request.getLocationUrl(),
                request.getReminderMinutesBefore()
        );

        Schedule saved = scheduleRepository.save(updated);
        return ScheduleResponse.from(saved);
    }

    @Transactional
    public void delete(Long userId, Long scheduleId) {
        Schedule schedule = findScheduleAndValidate(userId, scheduleId);
        Schedule cancelled = schedule.cancel();
        scheduleRepository.save(cancelled);
    }

    public List<ScheduleResponse> getUpcoming(Long userId) {
        Couple couple = coupleService.findActiveCoupleByUserId(userId);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sevenDaysLater = now.plusDays(7);

        return scheduleRepository.findUpcomingByCoupleId(couple.getId(), now, sevenDaysLater)
                .stream()
                .map(ScheduleResponse::from)
                .toList();
    }

    private Schedule findScheduleAndValidate(Long userId, Long scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SCHEDULE_NOT_FOUND));

        if (!schedule.getCouple().isMember(userId)) {
            throw new BusinessException(ErrorCode.NOT_COUPLE_MEMBER);
        }

        return schedule;
    }
}
