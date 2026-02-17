package com.couple.alarm.domain.couple.repository;

import com.couple.alarm.domain.couple.entity.Couple;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CoupleRepository extends JpaRepository<Couple, Long> {

    @Query("SELECT c FROM Couple c WHERE (c.user1.id = :userId OR c.user2.id = :userId) AND c.status = 'ACTIVE'")
    Optional<Couple> findActiveByUserId(@Param("userId") Long userId);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Couple c " +
            "WHERE (c.user1.id = :userId OR c.user2.id = :userId) AND c.status = 'ACTIVE'")
    boolean existsActiveByUserId(@Param("userId") Long userId);

    @Query("SELECT c FROM Couple c " +
            "WHERE ((c.user1.id = :user1Id AND c.user2.id = :user2Id) " +
            "OR (c.user1.id = :user2Id AND c.user2.id = :user1Id)) " +
            "AND c.status = 'DISCONNECTED'")
    Optional<Couple> findDisconnectedByUserIds(@Param("user1Id") Long user1Id,
                                                @Param("user2Id") Long user2Id);
}
