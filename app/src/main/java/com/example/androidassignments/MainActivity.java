package com.example.androidassignments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private static final String ACTIVITY_NAME = "MainActivity";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button loginButton = findViewById(R.id.loginButton);
        Button listButton = findViewById(R.id.ListItemsButton);
        Button chatButton = findViewById(R.id.chatButton);
        Button testToolbarButton = findViewById(R.id.testToolbarButton);
        Button wf_button = findViewById(R.id.wf_button);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });
        listButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent  intent = new Intent(MainActivity.this, ListItemsActivity.class);
                startActivity(intent);
            }

        });
        chatButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.i(ACTIVITY_NAME, "User clicked Start Chat");
                Intent intent = new Intent(MainActivity.this, ChatWindow.class);
                startActivity(intent);
            }

        });
        testToolbarButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, TestToolbar.class);
                startActivity(intent);
            }
        });
        wf_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, WeatherForecast.class);
                startActivity(intent);
            }
        });


    }
    @Override
    protected void onStart(){
        MainActivity.super.onStart();
        Log.i(ACTIVITY_NAME, "onStart() called");
    }
    @Override
    protected void onResume(){
        MainActivity.super.onResume();
        Log.i(ACTIVITY_NAME, "onResume() called");
    }
    @Override
    protected void onPause(){
        MainActivity.super.onPause();
        Log.i(ACTIVITY_NAME,"onPause() called");
    }
    @Override
    protected void onStop() {
        MainActivity.super.onStop();
        Log.i(ACTIVITY_NAME,"onStop() called");

    }
    @Override
    protected void onDestroy(){
        MainActivity.super.onDestroy();
        Log.i(ACTIVITY_NAME,"onDestroy() called");

    }
    @Override
    protected void onSaveInstanceState(Bundle outState){
        MainActivity.super.onSaveInstanceState(outState);
        Log.i(ACTIVITY_NAME,"onSaveInstanceState() called");
    }
    @Override
    protected void onRestoreInstanceState(Bundle saveInstanceState){
        MainActivity.super.onRestoreInstanceState(saveInstanceState);
        Log.i(ACTIVITY_NAME,"onRestoreInstanceState() called");
    }
}