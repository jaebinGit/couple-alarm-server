package com.couple.alarm.support;

import com.couple.alarm.domain.couple.entity.Couple;
import com.couple.alarm.domain.couple.entity.CoupleRequest;
import com.couple.alarm.domain.user.entity.User;
import com.couple.alarm.domain.user.enums.Gender;

import java.lang.reflect.Field;

public class TestEntityFactory {

    public static User createUser(Long id, String email, String nickname) {
        User user = User.create(email, "encoded-password", nickname, Gender.MALE);
        setId(user, id);
        return user;
    }

    public static Couple createCouple(Long id, User user1, User user2) {
        Couple couple = Couple.create(user1, user2);
        setId(couple, id);
        return couple;
    }

    public static CoupleRequest createCoupleRequest(Long id, User sender, User receiver) {
        CoupleRequest request = CoupleRequest.create(sender, receiver);
        setId(request, id);
        return request;
    }

    private static void setId(Object entity, Long id) {
        try {
            Field idField = findIdField(entity.getClass());
            idField.setAccessible(true);
            idField.set(entity, id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set ID on entity", e);
        }
    }

    private static Field findIdField(Class<?> clazz) throws NoSuchFieldException {
        try {
            return clazz.getDeclaredField("id");
        } catch (NoSuchFieldException e) {
            if (clazz.getSuperclass() != null) {
                return findIdField(clazz.getSuperclass());
            }
            throw e;
        }
    }
}
