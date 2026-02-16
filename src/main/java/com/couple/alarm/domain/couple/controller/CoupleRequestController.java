package com.couple.alarm.domain.couple.controller;

import com.couple.alarm.domain.couple.dto.CoupleRequestResponse;
import com.couple.alarm.domain.couple.dto.SendCoupleRequest;
import com.couple.alarm.domain.couple.service.CoupleRequestService;
import com.couple.alarm.global.dto.ApiResponse;
import com.couple.alarm.global.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/couple-requests")
@RequiredArgsConstructor
public class CoupleRequestController {

    private final CoupleRequestService coupleRequestService;

    @PostMapping
    public ResponseEntity<ApiResponse<CoupleRequestResponse>> send(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody SendCoupleRequest request) {
        CoupleRequestResponse response = coupleRequestService.send(userDetails.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @GetMapping("/received")
    public ResponseEntity<ApiResponse<List<CoupleRequestResponse>>> getReceived(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<CoupleRequestResponse> responses = coupleRequestService.getReceivedRequests(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/sent")
    public ResponseEntity<ApiResponse<List<CoupleRequestResponse>>> getSent(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<CoupleRequestResponse> responses = coupleRequestService.getSentRequests(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<ApiResponse<CoupleRequestResponse>> accept(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id) {
        CoupleRequestResponse response = coupleRequestService.accept(userDetails.getUserId(), id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<CoupleRequestResponse>> reject(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id) {
        CoupleRequestResponse response = coupleRequestService.reject(userDetails.getUserId(), id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> cancel(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id) {
        coupleRequestService.cancel(userDetails.getUserId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "커플 신청이 취소되었습니다."));
    }
}
