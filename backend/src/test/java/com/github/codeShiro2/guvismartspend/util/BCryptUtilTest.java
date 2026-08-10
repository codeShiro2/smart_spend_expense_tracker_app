package com.github.codeShiro2.guvismartspend.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BCryptUtilTest {

    @Test
    void encryptPassword_shouldReturnEncodedPassword() {
        String password = "password123";

        String encodedPassword =
                BCryptUtil.encryptPassword(password);

        assertNotNull(encodedPassword);
        assertNotEquals(password, encodedPassword);
        assertFalse(encodedPassword.isBlank());
    }

    @Test
    void matches_shouldReturnTrueForCorrectPassword() {
        String password = "password123";

        String encodedPassword =
                BCryptUtil.encryptPassword(password);

        assertTrue(
                BCryptUtil.matches(password, encodedPassword)
        );
    }

    @Test
    void matches_shouldReturnFalseForIncorrectPassword() {
        String password = "password123";

        String encodedPassword =
                BCryptUtil.encryptPassword(password);

        assertFalse(
                BCryptUtil.matches("wrongPassword", encodedPassword)
        );
    }

    @Test
    void encryptPassword_shouldGenerateDifferentHashesForSamePassword() {
        String password = "password123";

        String firstHash =
                BCryptUtil.encryptPassword(password);

        String secondHash =
                BCryptUtil.encryptPassword(password);

        assertNotEquals(firstHash, secondHash);

        assertTrue(BCryptUtil.matches(password, firstHash));
        assertTrue(BCryptUtil.matches(password, secondHash));
    }

    @Test
    void matches_shouldReturnFalseForDifferentPassword() {
        String encodedPassword =
                BCryptUtil.encryptPassword("password123");

        assertFalse(
                BCryptUtil.matches("anotherPassword", encodedPassword)
        );
    }
}
