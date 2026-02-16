package com.couple.alarm.domain.schedule.service;

import com.couple.alarm.domain.notification.service.NotificationService;
import com.couple.alarm.domain.schedule.entity.Schedule;
import com.couple.alarm.domain.schedule.repository.ScheduleRepository;
import com.couple.alarm.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleNotificationService {

    private final ScheduleRepository scheduleRepository;
    private final NotificationService notificationService;

    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void sendUpcomingScheduleReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Schedule> schedules = scheduleRepository.findSchedulesNeedingReminder(now);

        for (Schedule schedule : schedules) {
            try {
                User creator = schedule.getCreatedBy();
                User partner = schedule.getCouple().getPartner(creator.getId());

                notificationService.notifyScheduleReminder(schedule, partner);
                notificationService.notifyScheduleReminder(schedule, creator);

                Schedule marked = schedule.markNotificationSent();
                scheduleRepository.save(marked);

                log.info("Sent reminder for schedule {} ({})", schedule.getId(), schedule.getTitle());
            } catch (Exception e) {
                log.error("Failed to send reminder for schedule {}: {}", schedule.getId(), e.getMessage());
            }
        }
    }
}
