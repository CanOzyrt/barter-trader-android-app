package com.group16.barter_trader;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UserValidator {

    public static boolean isNameValid(String name) {
        return name != null && !name.isEmpty();
    }

    /**
     * Validates that the email address entered by the user is a Dal email and match the following
     * pattern: [a-zA-Z0-9._%+-]@dal.ca.
     *
     * @param emailAddress (String) - Email address entered by the user in the editTextEmailAddress textbox.
     * @return (boolean) - True if the email address matches the pattern, False if it doesn't.
     */
    public static boolean isDALEmailAddress(String emailAddress) {
        String email_pattern = "^[a-zA-Z0-9._%+-]+@dal\\.ca$";
        Pattern regex = Pattern.compile(email_pattern);
        Matcher matcher = regex.matcher(emailAddress);
        return matcher.matches();
    }

    /**
     * Validates that the password entered by the user match the required pattern (min 6 characters)
     * and that both entered password are identical.
     *
     * @param password (String) - Password entered by the user in editTextPassword textbox.
     * @param passwordConfirmation (String) - Password entered by the user in editTextPasswordConfirmation textbox.
     * @return (boolean) - True if the password matches the required pattern and both passwords are
     * identical.
     */
    public static boolean isPasswordValid(String password, String passwordConfirmation) {
        // Validate passwords
        return isPasswordStrong(password) && password.equals(passwordConfirmation);
    }

    /**
     * Check if password is strong based on specified criteria.
     *
     * @param password (String) - Password to be checked.
     * @return (boolean) - True if the password meets the requirements, False otherwise.
     */
    public static boolean isPasswordStrong(String password) {
        String regexPattern = "^.{6,}$"; // Min 6 character
        Pattern pattern = Pattern.compile(regexPattern);
        Matcher matcher = pattern.matcher(password);
        return matcher.matches();
    }
}
