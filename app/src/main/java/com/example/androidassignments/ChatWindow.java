package com.example.androidassignments;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class ChatWindow extends AppCompatActivity {
    private ListView chatListView;
    private EditText message;
    private Button sendButton;
    private ArrayList<String> chatMessages;
    private ChatAdapter adapter;
    private ChatDatabaseHelper dbHelper;
    private SQLiteDatabase db;
    private final String ACTIVITY_NAME = "Chat Window Activity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chat_window);
        chatListView = findViewById(R.id.chatListView);
        message = findViewById(R.id.messageEditText);
        sendButton = findViewById(R.id.sendButton);
        chatMessages = new ArrayList<>();
        ChatAdapter messageAdapter =new ChatAdapter( this );
        chatListView.setAdapter (messageAdapter);
        dbHelper = new ChatDatabaseHelper(this);
        db = dbHelper.getWritableDatabase();

        Log.i(ACTIVITY_NAME, "Database has been opened");
        loadMessages();

        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = message.getText().toString().trim();
                if (!text.isEmpty()) {
                    chatMessages.add(text);
                    messageAdapter.notifyDataSetChanged();
                    message.setText("");

                    ContentValues cv = new ContentValues();
                    cv.put(ChatDatabaseHelper.KEY_MESSAGE, text);

                    long newId = db.insert(ChatDatabaseHelper.TABLE_NAME, null, cv);

                    Log.i(ACTIVITY_NAME, "Message" + text);
                    Log.i(ACTIVITY_NAME, "Message inserted with ID: " + newId);

                }
            }
        });
    }
    private void loadMessages(){
        String query = "SELECT * FROM " + ChatDatabaseHelper.TABLE_NAME;
        Cursor cursor = db.rawQuery(query, null);
        Log.i(ACTIVITY_NAME, "Column count is: " +cursor.getColumnCount() );

        for (int i = 0; i < cursor.getColumnCount(); i++){
            Log.i(ACTIVITY_NAME, "Column" + i + ": " + cursor.getColumnName(i));
        }
        int messageColumnIndex = cursor.getColumnIndex(ChatDatabaseHelper.KEY_MESSAGE);


        if (messageColumnIndex >= 0) {
            cursor.moveToFirst();

            while (!cursor.isAfterLast()) {
                String messageText = cursor.getString(messageColumnIndex);
                Log.i(ACTIVITY_NAME, "SQL MESSAGE: " + messageText);
                chatMessages.add(messageText);
                cursor.moveToNext();
            }
            Log.i(ACTIVITY_NAME, "Loaded " + chatMessages.size() + " messages");

        }else{
            Log.e(ACTIVITY_NAME, "Column not found!");
        }
        cursor.close();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null && db.isOpen()) {
            db.close();
            Log.i(ACTIVITY_NAME, "Database is now closed");
        }

        Log.i(ACTIVITY_NAME, "onDestroy() called");
    }

    private class ChatAdapter extends ArrayAdapter<String> {
        public ChatAdapter(Context ctx) {
            super(ctx, 0);
        }
        @Override
        public int getCount(){
            return chatMessages.size();
        }
        public String getItem(int position){
            return chatMessages.get(position);
        }
        public View getView(int position, View convertView, ViewGroup parent){

            LayoutInflater inflater= ChatWindow.this.getLayoutInflater();
            View result = null;
            if (position % 2 == 0){
                result = inflater.inflate(R.layout.chat_row_incoming, null);

            }else{
                result = inflater.inflate(R.layout.chat_row_outgoing, null);
            }
            TextView message = (TextView) result.findViewById(R.id.message_text);
            message.setText(getItem(position));
            return result;
        }
    }
}