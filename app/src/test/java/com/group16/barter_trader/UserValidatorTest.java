package com.group16.barter_trader;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class UserValidatorTest {

    @Test
    public void checkEmailIsValid() {
        assertTrue(UserValidator.isDALEmailAddress("ali@dal.ca"));
    }

    @Test
    public void checkEmailIsInvalid(){
        assertFalse(UserValidator.isDALEmailAddress("ali.dal.ca"));
        assertFalse(UserValidator.isDALEmailAddress(""));
        assertFalse(UserValidator.isDALEmailAddress("@dal.ca"));
        assertFalse(UserValidator.isDALEmailAddress("ali@gmail.com"));
    }

    @Test
    public void checkPasswordIsNotStrong(){
        assertFalse(UserValidator.isPasswordStrong("12345"));
    }

    @Test
    public void checkPasswordIsStrong(){
        assertTrue(UserValidator.isPasswordStrong("123456"));
    }

    @Test
    public void checkNameValid(){
        assertTrue(UserValidator.isNameValid("ali"));
        assertTrue(UserValidator.isNameValid("x"));
    }

    @Test
    public void checkNameInvalid(){
        assertFalse(UserValidator.isNameValid(""));
    }

    @Test
    public void checkIsPasswordValid() {
        assertTrue(UserValidator.isPasswordValid("abc123*", "abc123*"));
    }

    @Test
    public void checkIsPasswordInvalid() {
        assertFalse(UserValidator.isPasswordValid("123", "123"));
        assertFalse(UserValidator.isPasswordValid("abc123*", "456abc*"));
    }
}