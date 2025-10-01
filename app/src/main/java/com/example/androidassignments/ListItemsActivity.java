package com.example.androidassignments;

import static android.content.ContentValues.TAG;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.Switch;
import android.widget.Toast;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.androidassignments.LoginActivity;
import com.example.androidassignments.MainActivity;
import com.example.androidassignments.R;

public class ListItemsActivity extends AppCompatActivity {

    private ImageButton imageButton;
    private Switch switch1;
    private CheckBox checkBox3;
    private Bitmap capturedImage;
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;
    private static final String TAG = "ListItemsActivity";

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.i(TAG, "onCreate (ListItemsActivity) called");
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_list_items);

        Button loginButton = findViewById(R.id.loginButton);
        Button homeButton = findViewById(R.id.HomeButton);
        imageButton = findViewById(R.id.imageButton3);
        switch1 = findViewById(R.id.switch1);
        checkBox3 = findViewById(R.id.checkBox2);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ListItemsActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });

        homeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ListItemsActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        imageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCamera();
            }
        });

        switch1.setOnCheckedChangeListener(((buttonView, isChecked) -> {
            if (isChecked) {
                Toast.makeText(getApplicationContext(), getString(R.string.on_switch), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getApplicationContext(),
                        getString(R.string.off_switch), Toast.LENGTH_LONG).show();
            }
        }));

        checkBox3.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                new AlertDialog.Builder(this)
                        .setTitle(R.string.dialog)
                        .setMessage(R.string.message)
                        .setPositiveButton(R.string.OK_message, (dialog, which) -> {
                            String response = "Here is my response";
                            Toast.makeText(this, response, Toast.LENGTH_SHORT).show();

                            Intent resultIntent = new Intent();
                            resultIntent.putExtra("Response", response);
                            setResult(Activity.RESULT_OK, resultIntent);

                            finish();
                        })
                        .setNegativeButton(R.string.Cancel_message, (dialog, which) -> {
                            buttonView.setChecked(false);
                            dialog.dismiss();
                        })
                        .setOnCancelListener(dialog -> {
                            buttonView.setChecked(false);
                        })
                        .show();
            }
        });
    }

    private void openCamera() {

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA)) {

                Toast.makeText(this, "Camera permission is needed to take photos", Toast.LENGTH_SHORT).show();
            }

            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST_CODE);
        } else {
            launchCamera();
        }
    }

    private void launchCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        } else {
            Toast.makeText(this, "No Camera app found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                Toast.makeText(this, "Camera permission denied. Cannot take photos", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            Bundle extras = data.getExtras();
            capturedImage = (Bitmap) extras.get("data"); // This is a small thumbnail
            imageButton.setImageBitmap(capturedImage);  // Replace button image
        }
    }

    protected void onResume() {
        super.onResume();
        Log.i(TAG, "onResume (ListItemsActivity) called");
    }

    protected void onStart() {
        super.onStart();
        Log.i(TAG, "onStart (ListItemsActivity) called");
    }

    protected void onPause() {
        super.onPause();
        Log.i(TAG, "onPause (ListItemsActivity) called");
    }

    protected void onStop() {
        super.onStop();
        Log.i(TAG, "onStop (ListItemsActivity) called");
    }
    protected void onDestroy() {
        super.onDestroy();
        Log.i(TAG, "onDestroy (ListItemsActivity) called");
    }

    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        Log.i(TAG, "onSaveInstanceState (ListItemsActivity) called");
    }

    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        Log.i(TAG, "onRestoreInstanceState (ListItemsActivity) called");
    }

    protected void print(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}