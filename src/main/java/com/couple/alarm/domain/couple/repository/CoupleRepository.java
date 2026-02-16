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
}
