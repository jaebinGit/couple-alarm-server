package com.couple.alarm.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Common
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "잘못된 입력입니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "인증이 필요합니다."),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),

    // Auth
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 사용중인 이메일입니다."),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다."),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "유효하지 않은 토큰입니다."),
    EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, "만료된 토큰입니다."),

    // User
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."),

    // Couple
    COUPLE_NOT_FOUND(HttpStatus.NOT_FOUND, "커플 정보를 찾을 수 없습니다."),
    ALREADY_COUPLED(HttpStatus.CONFLICT, "이미 커플 상태입니다."),
    SELF_COUPLE_REQUEST(HttpStatus.BAD_REQUEST, "자기 자신에게 커플 신청할 수 없습니다."),
    DUPLICATE_COUPLE_REQUEST(HttpStatus.CONFLICT, "이미 커플 신청을 보냈습니다."),
    COUPLE_REQUEST_NOT_FOUND(HttpStatus.NOT_FOUND, "커플 신청을 찾을 수 없습니다."),
    NOT_COUPLE_REQUEST_RECEIVER(HttpStatus.FORBIDDEN, "해당 커플 신청의 수신자가 아닙니다."),
    NOT_COUPLE_REQUEST_SENDER(HttpStatus.FORBIDDEN, "해당 커플 신청의 발신자가 아닙니다."),

    // Schedule
    SCHEDULE_NOT_FOUND(HttpStatus.NOT_FOUND, "일정을 찾을 수 없습니다."),
    NOT_COUPLE_MEMBER(HttpStatus.FORBIDDEN, "해당 커플의 멤버가 아닙니다."),
    SCHEDULE_IN_PAST(HttpStatus.BAD_REQUEST, "과거 일정은 등록할 수 없습니다."),

    // Notification
    NOTIFICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "알림을 찾을 수 없습니다."),

    // File Upload
    INVALID_FILE_TYPE(HttpStatus.BAD_REQUEST, "허용되지 않는 파일 형식입니다. (jpeg, png, gif, webp만 허용)"),
    FILE_UPLOAD_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "파일 업로드에 실패했습니다.");

    private final HttpStatus status;
    private final String message;
}
