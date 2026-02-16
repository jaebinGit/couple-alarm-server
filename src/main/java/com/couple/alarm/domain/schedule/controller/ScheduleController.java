package com.couple.alarm.domain.schedule.controller;

import com.couple.alarm.domain.schedule.dto.CreateScheduleRequest;
import com.couple.alarm.domain.schedule.dto.ScheduleResponse;
import com.couple.alarm.domain.schedule.dto.UpdateScheduleRequest;
import com.couple.alarm.domain.schedule.service.ScheduleService;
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
@RequestMapping("/api/v1/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @PostMapping
    public ResponseEntity<ApiResponse<ScheduleResponse>> create(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CreateScheduleRequest request) {
        ScheduleResponse response = scheduleService.create(userDetails.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ScheduleResponse>>> getByMonth(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam int year,
            @RequestParam int month) {
        List<ScheduleResponse> responses = scheduleService.getByMonth(userDetails.getUserId(), year, month);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ScheduleResponse>> getById(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id) {
        ScheduleResponse response = scheduleService.getById(userDetails.getUserId(), id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ScheduleResponse>> update(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody UpdateScheduleRequest request) {
        ScheduleResponse response = scheduleService.update(userDetails.getUserId(), id, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id) {
        scheduleService.delete(userDetails.getUserId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "일정이 삭제되었습니다."));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<List<ScheduleResponse>>> getUpcoming(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<ScheduleResponse> responses = scheduleService.getUpcoming(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }
}
