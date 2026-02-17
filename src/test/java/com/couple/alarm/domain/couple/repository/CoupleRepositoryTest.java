package com.couple.alarm.domain.couple.repository;

import com.couple.alarm.domain.couple.entity.Couple;
import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.domain.user.enums.Gender;
import com.couple.alarm.domain.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class CoupleRepositoryTest {

    @Autowired
    private CoupleRepository coupleRepository;

    @Autowired
    private UserRepository userRepository;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        user1 = userRepository.save(User.create("user1@test.com", "pw", "유저1", Gender.MALE));
        user2 = userRepository.save(User.create("user2@test.com", "pw", "유저2", Gender.FEMALE));
    }

    @Test
    @DisplayName("findActiveByUserId - ACTIVE 커플을 찾는다")
    void findActiveByUserId_shouldFindActiveCouple() {
        Couple couple = coupleRepository.save(Couple.create(user1, user2));

        Optional<Couple> found = coupleRepository.findActiveByUserId(user1.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(couple.getId());
    }

    @Test
    @DisplayName("findActiveByUserId - DISCONNECTED 커플은 찾지 않는다")
    void findActiveByUserId_shouldNotFindDisconnectedCouple() {
        Couple couple = coupleRepository.save(Couple.create(user1, user2));
        coupleRepository.save(couple.disconnect());

        Optional<Couple> found = coupleRepository.findActiveByUserId(user1.getId());

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("existsActiveByUserId - ACTIVE 커플이 있으면 true")
    void existsActiveByUserId_shouldReturnTrueForActiveCouple() {
        coupleRepository.save(Couple.create(user1, user2));

        assertThat(coupleRepository.existsActiveByUserId(user1.getId())).isTrue();
        assertThat(coupleRepository.existsActiveByUserId(user2.getId())).isTrue();
    }

    @Test
    @DisplayName("existsActiveByUserId - DISCONNECTED 커플이면 false")
    void existsActiveByUserId_shouldReturnFalseForDisconnectedCouple() {
        Couple couple = coupleRepository.save(Couple.create(user1, user2));
        coupleRepository.save(couple.disconnect());

        assertThat(coupleRepository.existsActiveByUserId(user1.getId())).isFalse();
    }

    @Test
    @DisplayName("findDisconnectedByUserIds - DISCONNECTED 커플을 양방향으로 찾는다")
    void findDisconnectedByUserIds_shouldFindInBothDirections() {
        Couple couple = coupleRepository.save(Couple.create(user1, user2));
        coupleRepository.save(couple.disconnect());

        // user1, user2 순서
        Optional<Couple> found1 = coupleRepository.findDisconnectedByUserIds(
                user1.getId(), user2.getId());
        assertThat(found1).isPresent();

        // 반대 순서로도 찾을 수 있다
        Optional<Couple> found2 = coupleRepository.findDisconnectedByUserIds(
                user2.getId(), user1.getId());
        assertThat(found2).isPresent();
    }

    @Test
    @DisplayName("findDisconnectedByUserIds - ACTIVE 커플은 찾지 않는다")
    void findDisconnectedByUserIds_shouldNotFindActiveCouple() {
        coupleRepository.save(Couple.create(user1, user2));

        Optional<Couple> found = coupleRepository.findDisconnectedByUserIds(
                user1.getId(), user2.getId());

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("findDisconnectedByUserIds - 해당 유저 쌍이 없으면 empty")
    void findDisconnectedByUserIds_shouldReturnEmptyForNonExistentPair() {
        Optional<Couple> found = coupleRepository.findDisconnectedByUserIds(
                user1.getId(), user2.getId());

        assertThat(found).isEmpty();
    }
}
