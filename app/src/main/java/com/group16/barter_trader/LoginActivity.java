package com.group16.barter_trader;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

public class LoginActivity extends AppCompatActivity {

    public static final String USER_ID = "USER_ID";

    private EditText editTextEmail;
    private EditText editTextPassword;

    private FirebaseAuthHelper firebaseAuthHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        firebaseAuthHelper = new FirebaseAuthHelper();

        // Assign view elements to variables
        editTextEmail = findViewById(R.id.editTextLoginEmail);
        editTextPassword = findViewById(R.id.editTextLoginPassword);
        Button buttonLogin = findViewById(R.id.buttonLogin);
        TextView textViewRegister = findViewById(R.id.textViewRegister);

        textViewRegister.setOnClickListener(v -> {
            // Redirect to the registration activity
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        buttonLogin.setOnClickListener(view -> {
            String email = editTextEmail.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (UserInputValidator.validateLoginInputs(view, email, password)) {
                firebaseAuthHelper.signIn(email, password, task -> {
                    if (task.isSuccessful()) {
                        UserInputValidator.showSnackbar(view, "Login successful.");
                        redirectToProviderPage();
                    } else {
                        UserInputValidator.showSnackbar(view, getString(R.string.login_failed));
                    }
                });
            }
        });

    }

    private void redirectToProviderPage(){
        Intent intent = new Intent(this, ProviderActivity.class);
        startActivity(intent);
    }
}
