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
    }
    @Override
    protected void onStart(){
        MainActivity.super.onStart();
        Log.i("MainActivity", "onStart() called");
    }
    @Override
    protected void onResume(){
        MainActivity.super.onResume();
        Log.i("MainActivity", "onResume() called");
    }
    @Override
    protected void onPause(){
        MainActivity.super.onPause();
        Log.i("MainActivity","onPause() called");
    }
    @Override
    protected void onStop() {
        MainActivity.super.onStop();
        Log.i("MainActivity","onStop() called");

    }
    @Override
    protected void onDestroy(){
        MainActivity.super.onDestroy();
        Log.i("MainActivity","onDestroy() called");

    }
    @Override
    protected void onSaveInstanceState(Bundle outState){
        MainActivity.super.onSaveInstanceState(outState);
        Log.i("MainActivity","onSaveInstanceState() called");
    }
    @Override
    protected void onRestoreInstanceState(Bundle saveInstanceState){
        MainActivity.super.onRestoreInstanceState(saveInstanceState);
        Log.i("MainActivity","onRestoreInstanceState() called");
    }
}