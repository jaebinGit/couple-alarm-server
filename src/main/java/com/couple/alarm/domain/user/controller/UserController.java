package com.couple.alarm.domain.user.controller;

import com.couple.alarm.domain.user.dto.*;
import com.couple.alarm.domain.user.service.UserService;
import com.couple.alarm.global.dto.ApiResponse;
import com.couple.alarm.global.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        UserProfileResponse response = userService.getProfile(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody UpdateProfileRequest request) {
        UserProfileResponse response = userService.updateProfile(userDetails.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<UserSearchResponse>> searchByCoupleCode(
            @RequestParam String coupleCode) {
        UserSearchResponse response = userService.searchByCoupleCode(coupleCode);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/me/profile-image/presigned-url")
    public ResponseEntity<ApiResponse<PresignedUrlResponse>> getProfileImageUploadUrl(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ProfileImageUploadRequest request) {
        PresignedUrlResponse response = userService.generateProfileImageUploadUrl(
                userDetails.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/me/profile-image")
    public ResponseEntity<ApiResponse<UserProfileResponse>> confirmProfileImage(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ProfileImageConfirmRequest request) {
        UserProfileResponse response = userService.confirmProfileImage(
                userDetails.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
