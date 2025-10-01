package com.example.androidassignments;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.annotation.SuppressLint;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.provider.MediaStore;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.Switch;


public class LoginActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "MyAppPrefs";
    private static final String TAG = "LoginActivity";
    private static final String EMAIL_KEY = "DefaultEmail";
    private static final String DEFAULT_EMAIL = "email@mydomain.ca";
    private SharedPreferences sharedPreferences;
    private EditText emailField;
    private EditText passwordField;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        loadEmail();

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        emailField = findViewById(R.id.editEmail);
        passwordField = findViewById(R.id.editPassword);


        Button homeButton = findViewById(R.id.loginButton);
        Button listButton = findViewById(R.id.ListItemsButton);


        homeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateInput()){
                    saveEmail();
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                }else{
                    Toast.makeText(LoginActivity.this, getString(R.string.login_success), Toast.LENGTH_SHORT).show();
                }

            }

        });
        listButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent  intent = new Intent(LoginActivity.this, ListItemsActivity.class);
                startActivity(intent);
            }

        });
    }

    private void loadEmail(){
        try{
            if (sharedPreferences != null && emailField != null){
                String savedEmail = sharedPreferences.getString(EMAIL_KEY, DEFAULT_EMAIL);
                emailField.setText(savedEmail);
                Log.i(TAG, "Loaded email: " + savedEmail);
            }

        }catch (Exception e){
            emailField.setText(DEFAULT_EMAIL);
        }
    }

    private boolean validateInput(){
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        if (email.isEmpty()){
            emailField.setError(getString(R.string.email_required));
            emailField.requestFocus();
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            emailField.setError(getString(R.string.email_required));
            emailField.requestFocus();
            return false;
        }

        if (password.isEmpty()){
            passwordField.setError(getString(R.string.email_required));
            passwordField.requestFocus();
            return false;
        }
        emailField.setError(null);
        passwordField.setError(null);

        return true;
    }

    private void saveEmail(){
        try{
            if (sharedPreferences != null && emailField != null){
                String currEmail = emailField.getText().toString().trim();

                if (!currEmail.isEmpty())  {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString(EMAIL_KEY, currEmail);
                    boolean success = editor.commit();
                }else{
                    Log.e(TAG, "Email is empty");


                }
            }
        }catch (Exception e){
            Log.e(TAG, "Error saving email: " + e.getMessage());
        }

    }

    @Override
    protected void onStart(){
        LoginActivity.super.onStart();
        Log.i("LoginActivity", "onStart() called");
    }
    @Override
    protected void onResume(){
        loadEmail();
        LoginActivity.super.onResume();
        Log.i("LoginActivity", "onResume() called");
    }
    @Override
    protected void onPause(){
        LoginActivity.super.onPause();
        Log.i("LoginActivity","onPause() called");
    }
    @Override
    protected void onStop() {
        LoginActivity.super.onStop();
        Log.i("LoginActivity","onStop() called");

    }
    @Override
    protected void onDestroy(){
        LoginActivity.super.onDestroy();
        Log.i("LoginActivity","onDestroy() called");

    }
    @Override
    protected void onSaveInstanceState(Bundle outState){
        LoginActivity.super.onSaveInstanceState(outState);
        Log.i("LoginActivity","onSaveInstanceState() called");

        try{
            if (emailField != null){
                String email = emailField.getText().toString();
                outState.putString("Email", email);
                Log.i(TAG, "Saved instance state: " + email);
            }
        } catch (Exception e) {
            Log.i(TAG, "Error loading saved instance state: " + e.getMessage());
        }
    }
    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        LoginActivity.super.onRestoreInstanceState(savedInstanceState);
        Log.i("LoginActivity", "onRestoreInstanceState() called");
        try{
            if (savedInstanceState != null && emailField != null){
                String email = savedInstanceState.getString("Email", DEFAULT_EMAIL);
                emailField.setText(email);
                Log.i(TAG, "Restored instance state: " + email);
            }

        }catch (Exception e){
            Log.e(TAG, "Error restoring instance state: " + e.getMessage());
        }
    }}