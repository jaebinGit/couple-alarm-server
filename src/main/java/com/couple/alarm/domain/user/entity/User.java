package com.couple.alarm.domain.user.entity;

import com.couple.alarm.domain.user.enums.Gender;
import com.couple.alarm.domain.user.enums.Role;
import com.couple.alarm.global.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 30)
    private String nickname;

    @Column(length = 15)
    private String phone;

    @Column(length = 512)
    private String profileImageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Gender gender;

    private LocalDate birthday;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Role role;

    @Column(unique = true, length = 8)
    private String coupleCode;

    public static User create(String email, String encodedPassword, String nickname, Gender gender) {
        User user = new User();
        user.email = email;
        user.password = encodedPassword;
        user.nickname = nickname;
        user.gender = gender;
        user.role = Role.USER;
        user.coupleCode = generateCoupleCode();
        return user;
    }

    public User updateProfile(String nickname, String phone, String profileImageUrl, LocalDate birthday) {
        User updated = new User();
        updated.id = this.id;
        updated.email = this.email;
        updated.password = this.password;
        updated.nickname = nickname != null ? nickname : this.nickname;
        updated.phone = phone != null ? phone : this.phone;
        updated.profileImageUrl = profileImageUrl != null ? profileImageUrl : this.profileImageUrl;
        updated.birthday = birthday != null ? birthday : this.birthday;
        updated.gender = this.gender;
        updated.role = this.role;
        updated.coupleCode = this.coupleCode;
        return updated;
    }

    private static String generateCoupleCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }
}
