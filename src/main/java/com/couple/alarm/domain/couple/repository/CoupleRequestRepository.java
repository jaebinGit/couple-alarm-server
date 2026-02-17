package com.couple.alarm.domain.couple.repository;

import com.couple.alarm.domain.couple.entity.CoupleRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CoupleRequestRepository extends JpaRepository<CoupleRequest, Long> {

    List<CoupleRequest> findByReceiverIdAndStatus(Long receiverId, CoupleRequest.RequestStatus status);

    List<CoupleRequest> findBySenderIdAndStatus(Long senderId, CoupleRequest.RequestStatus status);

    boolean existsBySenderIdAndReceiverIdAndStatus(Long senderId, Long receiverId,
                                                    CoupleRequest.RequestStatus status);

    @Modifying
    @Query("UPDATE CoupleRequest cr SET cr.status = 'CANCELLED' " +
            "WHERE (cr.sender.id = :userId OR cr.receiver.id = :userId) " +
            "AND cr.status = 'PENDING' AND cr.id <> :excludeId")
    void cancelAllPendingExcept(@Param("userId") Long userId, @Param("excludeId") Long excludeId);

    @Modifying
    @Query("UPDATE CoupleRequest cr SET cr.status = 'CANCELLED' " +
            "WHERE (cr.sender.id = :userId OR cr.receiver.id = :userId) " +
            "AND cr.status = 'PENDING'")
    void cancelAllPending(@Param("userId") Long userId);
}
