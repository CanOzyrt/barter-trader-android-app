package com.group16.barter_trader;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class FirebaseAuthHelper {

    private FirebaseAuth mAuth;

    public FirebaseAuthHelper() {
        this.mAuth = FirebaseAuth.getInstance();
    }
    public FirebaseAuthHelper(FirebaseAuth auth){
        this.mAuth = auth;
    }

    public void signIn(String email, String password, OnCompleteListener<AuthResult> listener) {
        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(listener);
    }

    public void register(String email, String password, OnCompleteListener<AuthResult> listener) {
        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(listener);
    }

    public boolean isUserAuthenticated() {
        return mAuth.getCurrentUser() != null;
    }

    public void redirectToLoginIfNotAuthenticated(Activity currentActivity) {
        if (!isUserAuthenticated()) {
            Intent intent = new Intent(currentActivity, LoginActivity.class);
            currentActivity.startActivity(intent);
            currentActivity.finish();
        }
    }

    public void logout(Activity currentActivity) {
        mAuth.signOut();
        Toast.makeText(currentActivity, "You've logged out", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(currentActivity, LoginActivity.class);
        currentActivity.startActivity(intent);
        currentActivity.finish();
    }

    public String getUserId(){
        return mAuth.getInstance().getCurrentUser().getUid();
    }
    
    public String getCurrentUserId() {
        if (mAuth.getCurrentUser() != null) {
            return mAuth.getCurrentUser().getUid();
        }
        return null;
    }
}
