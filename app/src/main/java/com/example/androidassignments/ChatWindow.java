package com.example.androidassignments;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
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
    private boolean isTablet = false;
    private FrameLayout frameLayout;
    private Cursor cursor;
    private static final int REQUEST_CODE_MESSAGE_DETAILS = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chat_window);
        chatListView = findViewById(R.id.chatListView);
        message = findViewById(R.id.messageEditText);
        sendButton = findViewById(R.id.sendButton);
        chatMessages = new ArrayList<>();
        adapter = new ChatAdapter(this);
        chatListView.setAdapter(adapter);
        dbHelper = new ChatDatabaseHelper(this);
        db = dbHelper.getWritableDatabase();
        frameLayout = findViewById(R.id.frameLayout);

        Log.i(ACTIVITY_NAME, "Database has been opened");
        loadMessages();

        isTablet = frameLayout != null;


        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = message.getText().toString().trim();
                if (!text.isEmpty()) {
                    chatMessages.add(text);
                    adapter.notifyDataSetChanged();
                    message.setText("");
                    ContentValues cv = new ContentValues();
                    cv.put(ChatDatabaseHelper.KEY_MESSAGE, text);

                    long newId = db.insert(ChatDatabaseHelper.TABLE_NAME, null, cv);

                    Log.i(ACTIVITY_NAME, "Message" + text);
                    Log.i(ACTIVITY_NAME, "Message inserted with ID: " + newId);
                }
            }
        });
        chatListView.setOnItemClickListener(((parent, view, position, id) -> {
            long messageId = id;

            if (messageId == -1) {
                Log.e(ACTIVITY_NAME, "Invalid message ID for position: " + position);
                return;
            }

            String messageText = chatMessages.get(position);

            if (isTablet){
                MessageFragment fragment = new MessageFragment(this);
                Bundle bundle = new Bundle();
                bundle.putString("message", messageText);
                bundle.putLong("id", messageId);
                fragment.setArguments(bundle);

                getSupportFragmentManager().beginTransaction().replace(R.id.frameLayout, fragment).commit();
            }else{
                Intent intent = new Intent(ChatWindow.this, MessageDetails.class);
                intent.putExtra("message", messageText);
                intent.putExtra("id", messageId);
                startActivityForResult(intent, REQUEST_CODE_MESSAGE_DETAILS);
            }
        }));
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_MESSAGE_DETAILS && resultCode == RESULT_OK) {
            if (data != null && data.hasExtra("deletedId")) {
                long deletedId = data.getLongExtra("deletedId", -1);
                if (deletedId != -1) {
                    deleteMessage(deletedId);
                }
            }
        }
    }

    private void loadMessages(){

        if (cursor != null && !cursor.isClosed()){
            cursor.close();
        }

        String query = "SELECT * FROM " + ChatDatabaseHelper.TABLE_NAME;
        cursor = db.rawQuery(query, null);
        Log.i(ACTIVITY_NAME, "Column count is: " +cursor.getColumnCount() );

        for (int i = 0; i < cursor.getColumnCount(); i++){
            Log.i(ACTIVITY_NAME, "Column" + i + ": " + cursor.getColumnName(i));
        }
        int messageColumnIndex = cursor.getColumnIndex(ChatDatabaseHelper.KEY_MESSAGE);

        chatMessages.clear();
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
        //cursor.close();
    }

    public void deleteMessage(long messageId) {
        int rowsDeleted = db.delete(ChatDatabaseHelper.TABLE_NAME,
                ChatDatabaseHelper.KEY_ID + " = ?",
                new String[]{String.valueOf(messageId)});
        Log.i(ACTIVITY_NAME, "Deleted " + rowsDeleted + " row(s) with ID: " + messageId);
        loadMessages();
        adapter.notifyDataSetChanged();
        if (isTablet) {
            getSupportFragmentManager().beginTransaction()
                    .remove(getSupportFragmentManager().findFragmentById(R.id.frameLayout))
                    .commit();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (cursor != null && !cursor.isClosed()){
            cursor.close();
        }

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
        @Override
        public String getItem(int position){

            return chatMessages.get(position);
        }
        @Override
        public long getItemId(int position) {
            if (cursor == null){
                return -1;
            }
            if (!cursor.moveToPosition(position)){
                return -1;
            }
            int idColumnIndex = cursor.getColumnIndex("id");

            if (idColumnIndex == -1){
                Log.e(ACTIVITY_NAME, "Not found");
                return -1;

            }

            return cursor.getLong(idColumnIndex);
        }

        @Override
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