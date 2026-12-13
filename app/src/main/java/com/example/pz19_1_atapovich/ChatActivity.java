package com.example.pz19_1_atapovich;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    ListView messagesList;
    EditText messageInput;
    Button sendButton;

    String myUid = UserStaticInfo.profileId;
    String companionId;
    String dialogId;

    DatabaseReference messagesRef;
    List<String> messages = new ArrayList<>();
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        messagesList = findViewById(R.id.messagesList);
        messageInput = findViewById(R.id.messageInput);
        sendButton = findViewById(R.id.sendButton);

        companionId = getIntent().getStringExtra("companionId");
        if (companionId == null || companionId.isEmpty()) {
            Toast.makeText(this, "Ошибка: не передан собеседник", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        dialogId = myUid.compareTo(companionId) < 0
                ? myUid + "_" + companionId
                : companionId + "_" + myUid;

        messagesRef = FirebaseDatabase.getInstance().getReference("Messages").child(dialogId);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, messages);
        messagesList.setAdapter(adapter);

        messagesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messages.clear();
                for (DataSnapshot msg : snapshot.getChildren()) {
                    Message m = msg.getValue(Message.class);
                    if (m != null) messages.add(m.text);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });

        sendButton.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String text = messageInput.getText().toString().trim();
        if (text.isEmpty()) return;

        long time = System.currentTimeMillis();
        Message message = new Message(myUid, text, time);
        messagesRef.push().setValue(message);

        DatabaseReference chatsRef = FirebaseDatabase.getInstance().getReference("Chats");
        chatsRef.child(myUid).child(dialogId).child("lastMessage").setValue(text);
        chatsRef.child(myUid).child(dialogId).child("lastTime").setValue(time);
        chatsRef.child(myUid).child(dialogId).child("companionId").setValue(companionId);

        chatsRef.child(companionId).child(dialogId).child("lastMessage").setValue(text);
        chatsRef.child(companionId).child(dialogId).child("lastTime").setValue(time);
        chatsRef.child(companionId).child(dialogId).child("companionId").setValue(myUid);

        messageInput.setText("");
    }
}