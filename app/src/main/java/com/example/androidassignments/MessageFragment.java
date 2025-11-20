package com.example.androidassignments;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class MessageFragment extends Fragment {
    private ChatWindow chatWindowActivity;

    public MessageFragment(ChatWindow chatWindow) {
        this.chatWindowActivity = chatWindow;
    }

    public MessageFragment() {
        this.chatWindowActivity = null;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_message_details, container, false);
        Bundle bundle = getArguments();
        if (bundle != null) {
            String messageText = bundle.getString("message");
            long messageId = bundle.getLong("id", -1);
            TextView messageTextView = view.findViewById(R.id.detailsMessageText);
            TextView idTextView = view.findViewById(R.id.detailsMessageId);
            messageTextView.setText(messageText);
            idTextView.setText("ID: " + messageId);
            Button deleteButton = view.findViewById(R.id.deleteButton);
            deleteButton.setOnClickListener(v -> {
                if (chatWindowActivity != null) {
                    chatWindowActivity.deleteMessage(messageId);
                } else {
                    Activity activity = getActivity();
                    if (activity != null && activity instanceof MessageDetails) {
                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("deletedId", messageId);
                        activity.setResult(Activity.RESULT_OK, resultIntent);
                        activity.finish();
                    }
                }
            });


        }
        return view;
    }
}
