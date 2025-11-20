package com.example.androidassignments;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentTransaction;

public class MessageDetails extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_message_details);
        Intent intent = getIntent();
        String messageText = intent.getStringExtra("message");
        long messageId = intent.getLongExtra("id", -1);
        Bundle bundle = new Bundle();
        bundle.putString("message", messageText);
        bundle.putLong("id", messageId);
        MessageFragment fragment = new MessageFragment();
        fragment.setArguments(bundle);
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.messageDetailsFrame, fragment);
        transaction.commit();
        }
    }
