package com.group16.barter_trader;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

// Firebase
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseUser;

public class RegisterActivity extends AppCompatActivity {

    private EditText editTextName;
    private EditText editTextEmail;
    private EditText editTextPassword;
    private EditText editTextPasswordConfirmation;

    private FirebaseAuthHelper mAuthHelper;
    private FirebaseDBHelper mDbHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuthHelper = new FirebaseAuthHelper();
        mDbHelper = new FirebaseDBHelper(getString(R.string.firebaseURL));

        // Assign view elements to variables
        editTextName = findViewById(R.id.editTextName);
        editTextEmail = findViewById(R.id.editTextEmailAddress);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextPasswordConfirmation = findViewById(R.id.editTextPasswordConfirmation);
        Button buttonRegister = findViewById(R.id.buttonRegister);
        TextView textViewLogin = findViewById(R.id.textViewLogin);

        textViewLogin.setOnClickListener(v -> {
            // Redirect to the registration activity
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        buttonRegister.setOnClickListener(view -> {
            // Get user's info from form
            String name = editTextName.getText().toString().trim();
            String email = editTextEmail.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();
            String passwordConfirmation = editTextPasswordConfirmation.getText().toString().trim();

            if (UserInputValidator.validateRegistrationInputs(view, name, email, password, passwordConfirmation)) {
                mAuthHelper.register(email, password, task -> {
                    if (task.isSuccessful()) {
                        handleSuccessfulRegistration(view, name, email, task);
                    } else {
                        handleFailedRegistration(view, task);
                    }
                });
            }
        });

    }

    private void redirectToProviderPage(){
        Intent intent = new Intent(this, ProviderActivity.class);
        startActivity(intent);
    }

    public void onBackButtonClicked(View view) {
        finish();
    }

    private void handleSuccessfulRegistration(View view, String name, String email, Task<AuthResult> task) {
        FirebaseUser newUser = task.getResult().getUser();
        String newUserId = newUser.getUid();
        mDbHelper.addToUserTable(newUserId, name, email);
        UserInputValidator.showSnackbar(view, "Registration successful.");
        redirectToProviderPage();
    }

    private void handleFailedRegistration(View view, Task<AuthResult> task) {
        UserInputValidator.showSnackbar(view, "Registration failed. " + task.getException().getMessage());
    }
}