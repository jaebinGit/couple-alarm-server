package com.couple.alarm.domain.schedule.repository;

import com.couple.alarm.domain.schedule.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    @Query("SELECT s FROM Schedule s WHERE s.couple.id = :coupleId " +
            "AND YEAR(s.startDateTime) = :year AND MONTH(s.startDateTime) = :month " +
            "AND s.status <> 'CANCELLED' ORDER BY s.startDateTime ASC")
    List<Schedule> findByCoupleIdAndMonth(@Param("coupleId") Long coupleId,
                                          @Param("year") int year,
                                          @Param("month") int month);

    @Query("SELECT s FROM Schedule s WHERE s.couple.id = :coupleId " +
            "AND s.startDateTime BETWEEN :start AND :end " +
            "AND s.status = 'UPCOMING' ORDER BY s.startDateTime ASC")
    List<Schedule> findUpcomingByCoupleId(@Param("coupleId") Long coupleId,
                                          @Param("start") LocalDateTime start,
                                          @Param("end") LocalDateTime end);

    @Query("SELECT s FROM Schedule s JOIN FETCH s.couple JOIN FETCH s.createdBy " +
            "WHERE s.notificationSent = false AND s.status = 'UPCOMING' " +
            "AND s.startDateTime > :now " +
            "AND FUNCTION('TIMESTAMPDIFF', MINUTE, :now, s.startDateTime) <= s.reminderMinutesBefore")
    List<Schedule> findSchedulesNeedingReminder(@Param("now") LocalDateTime now);
}
