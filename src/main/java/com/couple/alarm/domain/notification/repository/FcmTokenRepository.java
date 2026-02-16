package com.couple.alarm.domain.notification.repository;

import com.couple.alarm.domain.notification.entity.FcmToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FcmTokenRepository extends JpaRepository<FcmToken, Long> {

    List<FcmToken> findAllByUserId(Long userId);

    Optional<FcmToken> findByUserIdAndDeviceType(Long userId, String deviceType);

    void deleteAllByUserId(Long userId);
}
