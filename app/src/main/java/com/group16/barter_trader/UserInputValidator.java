package com.group16.barter_trader;

import android.view.View;

import com.google.android.material.snackbar.Snackbar;

public class UserInputValidator {
    public static boolean validateRegistrationInputs(View view, String name, String email, String password, String passwordConfirmation) {
        if (email.isEmpty() || password.isEmpty()) {
            showSnackbar(view, "Please enter both email and password.");
            return false;
        } else if (!UserValidator.isDALEmailAddress(email)) {
            showSnackbar(view, "Invalid email. Please enter your dal email");
            return false;
        } else if (!UserValidator.isPasswordValid(password, passwordConfirmation)) {
            showSnackbar(view, "Invalid or not matching passwords. Your password " +
                    "must be at least 6 characters and contain a letter, a number, and a special character.");
            return false;
        } else if (!UserValidator.isNameValid(name)) {
            showSnackbar(view, "Please enter your name.");
            return false;
        }
        return true;
    }

    // Validation method for login inputs
    public static boolean validateLoginInputs(View view, String email, String password) {
        if (email.isEmpty() || password.isEmpty()) {
            showSnackbar(view, "Please enter both email and password.");
            return false;
        }
        return true;
    }

    public static void showSnackbar(View view, String message) {
        Snackbar.make(view, message, 2000).show();
    }
}
