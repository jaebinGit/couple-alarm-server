package com.couple.alarm.domain.notification.controller;

import com.couple.alarm.domain.notification.dto.NotificationResponse;
import com.couple.alarm.domain.notification.dto.RegisterFcmTokenRequest;
import com.couple.alarm.domain.notification.entity.FcmToken;
import com.couple.alarm.domain.notification.repository.FcmTokenRepository;
import com.couple.alarm.domain.notification.service.NotificationService;
import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.domain.user.service.UserService;
import com.couple.alarm.global.dto.ApiResponse;
import com.couple.alarm.global.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final FcmTokenRepository fcmTokenRepository;
    private final UserService userService;

    @GetMapping("/api/v1/notifications")
    public ResponseEntity<ApiResponse<Page<NotificationResponse>>> getNotifications(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<NotificationResponse> responses = notificationService.getNotifications(userDetails.getUserId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @PutMapping("/api/v1/notifications/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id) {
        notificationService.markAsRead(userDetails.getUserId(), id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PutMapping("/api/v1/notifications/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        notificationService.markAllAsRead(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/api/v1/notifications/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        long count = notificationService.getUnreadCount(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(Map.of("unreadCount", count)));
    }

    @PostMapping("/api/v1/fcm-tokens")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> registerFcmToken(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody RegisterFcmTokenRequest request) {
        User user = userService.findUserById(userDetails.getUserId());
        String deviceType = request.getDeviceType() != null ? request.getDeviceType() : "UNKNOWN";

        Optional<FcmToken> existing = fcmTokenRepository.findByUserIdAndDeviceType(
                userDetails.getUserId(), deviceType);

        if (existing.isPresent()) {
            FcmToken updated = existing.get().withToken(request.getToken());
            fcmTokenRepository.save(updated);
        } else {
            FcmToken newToken = FcmToken.create(user, request.getToken(), deviceType);
            fcmTokenRepository.save(newToken);
        }

        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @DeleteMapping("/api/v1/fcm-tokens")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> deleteFcmToken(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        fcmTokenRepository.deleteAllByUserId(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
