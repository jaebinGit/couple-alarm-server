package com.couple.alarm.domain.user.service;

import com.couple.alarm.domain.user.dto.*;
import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.domain.user.repository.UserRepository;
import com.couple.alarm.global.exception.BusinessException;
import com.couple.alarm.global.exception.ErrorCode;
import com.couple.alarm.global.service.S3Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final S3Service s3Service;

    @Autowired
    public UserService(UserRepository userRepository,
                       @Autowired(required = false) S3Service s3Service) {
        this.userRepository = userRepository;
        this.s3Service = s3Service;
    }

    public UserProfileResponse getProfile(Long userId) {
        User user = findUserById(userId);
        return UserProfileResponse.from(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = findUserById(userId);
        User updated = user.updateProfile(
                request.getNickname(),
                request.getPhone(),
                request.getProfileImageUrl(),
                request.getBirthday()
        );
        User saved = userRepository.save(updated);
        return UserProfileResponse.from(saved);
    }

    public UserSearchResponse searchByCoupleCode(String coupleCode) {
        User user = userRepository.findByCoupleCode(coupleCode)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        return UserSearchResponse.from(user);
    }

    public PresignedUrlResponse generateProfileImageUploadUrl(Long userId, ProfileImageUploadRequest request) {
        if (s3Service == null) {
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }
        findUserById(userId);
        S3Service.PresignedUploadResult result = s3Service.generatePresignedUploadUrl(
                request.getFileName(), request.getContentType()
        );
        return PresignedUrlResponse.of(result.presignedUrl(), result.key(), result.publicUrl());
    }

    @Transactional
    public UserProfileResponse confirmProfileImage(Long userId, ProfileImageConfirmRequest request) {
        if (s3Service == null) {
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }
        String imageUrl = request.getImageUrl();
        if (!s3Service.isValidS3Url(imageUrl)) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        User user = findUserById(userId);
        User updated = user.updateProfile(null, null, imageUrl, null);
        User saved = userRepository.save(updated);
        return UserProfileResponse.from(saved);
    }

    public User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }
}
