package com.couple.alarm.domain.couple.controller;

import com.couple.alarm.domain.couple.dto.CoupleResponse;
import com.couple.alarm.domain.couple.dto.UpdateAnniversaryRequest;
import com.couple.alarm.domain.couple.service.CoupleService;
import com.couple.alarm.global.dto.ApiResponse;
import com.couple.alarm.global.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/couples")
@RequiredArgsConstructor
public class CoupleController {

    private final CoupleService coupleService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<CoupleResponse>> getMyCouple(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        CoupleResponse response = coupleService.getMyCouple(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/me/anniversary")
    public ResponseEntity<ApiResponse<CoupleResponse>> updateAnniversary(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody UpdateAnniversaryRequest request) {
        CoupleResponse response = coupleService.updateAnniversary(userDetails.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<Void>> disconnect(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        coupleService.disconnect(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "커플이 해제되었습니다."));
    }
}
