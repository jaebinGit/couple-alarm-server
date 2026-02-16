package com.couple.alarm.global.service;

import com.couple.alarm.global.config.S3Properties;
import com.couple.alarm.global.exception.BusinessException;
import com.couple.alarm.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnBean(S3Presigner.class)
public class S3Service {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    );
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".jpg", ".jpeg", ".png", ".gif", ".webp"
    );
    private static final Duration PRESIGNED_URL_EXPIRATION = Duration.ofMinutes(10);
    private static final String PROFILE_IMAGE_PREFIX = "profile-images/";

    private final S3Presigner s3Presigner;
    private final S3Properties s3Properties;

    public PresignedUploadResult generatePresignedUploadUrl(String originalFileName, String contentType) {
        validateContentType(contentType);

        String extension = extractAndValidateExtension(originalFileName);
        String key = PROFILE_IMAGE_PREFIX + UUID.randomUUID() + extension;

        PutObjectRequest objectRequest = PutObjectRequest.builder()
                .bucket(s3Properties.getS3().getBucket())
                .key(key)
                .contentType(contentType)
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(PRESIGNED_URL_EXPIRATION)
                .putObjectRequest(objectRequest)
                .build();

        PresignedPutObjectRequest presignedRequest = s3Presigner.presignPutObject(presignRequest);

        String publicUrl = String.format("https://%s.s3.%s.amazonaws.com/%s",
                s3Properties.getS3().getBucket(),
                s3Properties.getRegion(),
                key);

        log.info("Generated presigned URL for key: {}", key);

        return new PresignedUploadResult(
                presignedRequest.url().toString(),
                key,
                publicUrl
        );
    }

    public boolean isValidS3Url(String url) {
        if (url == null) {
            return false;
        }
        String expectedPrefix = String.format("https://%s.s3.%s.amazonaws.com/%s",
                s3Properties.getS3().getBucket(),
                s3Properties.getRegion(),
                PROFILE_IMAGE_PREFIX);
        return url.startsWith(expectedPrefix);
    }

    private void validateContentType(String contentType) {
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new BusinessException(ErrorCode.INVALID_FILE_TYPE);
        }
    }

    private String extractAndValidateExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            throw new BusinessException(ErrorCode.INVALID_FILE_TYPE);
        }
        String extension = fileName.substring(fileName.lastIndexOf('.')).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(ErrorCode.INVALID_FILE_TYPE);
        }
        return extension;
    }

    public record PresignedUploadResult(
            String presignedUrl,
            String key,
            String publicUrl
    ) {}
}
