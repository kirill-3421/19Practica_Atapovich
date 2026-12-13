package com.example.pz19_1_atapovich;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    ListView dialogsList;
    Button newChatButton;
    List<Dialog> dialogs = new ArrayList<>();
    DialogAdapter adapter;

    String myUid = UserStaticInfo.profileId;
    DatabaseReference chatsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (myUid == null || myUid.isEmpty()) {// <--- ВРЕМЕННО ДЛЯ ТЕСТА, ЕСЛИ profileId НЕ ПЕРЕДАЛСЯ
            android.util.Log.e("MYLOG", "myUid был null, поставил uid1 принудительно");
        }

        android.util.Log.d("MYLOG", "MainActivity started, myUid = " + myUid);

        dialogsList = findViewById(R.id.dialogsList);
        newChatButton = findViewById(R.id.newChatButton);

        adapter = new DialogAdapter();
        dialogsList.setAdapter(adapter);

        chatsRef = FirebaseDatabase.getInstance().getReference("Chats").child(myUid);

        chatsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                android.util.Log.d("MYLOG", "onDataChange: получено " + snapshot.getChildrenCount() + " детей");
                dialogs.clear();

                for (DataSnapshot child : snapshot.getChildren()) {
                    String dialogId = child.getKey();
                    String companionId = child.child("companionId").getValue(String.class);
                    String lastMessage = child.child("lastMessage").getValue(String.class);
                    Long lastTime = child.child("lastTime").getValue(Long.class);

                    android.util.Log.d("MYLOG", "Диалог: id=" + dialogId + ", companionId=" + companionId + ", msg=" + lastMessage);

                    if (companionId != null) {
                        Dialog d = new Dialog();
                        d.dialogId = dialogId;
                        d.companionId = companionId;
                        d.lastMessage = lastMessage != null ? lastMessage : "";
                        d.lastTime = lastTime != null ? lastTime : 0;
                        dialogs.add(d);
                    } else {
                        android.util.Log.e("MYLOG", "ПРОПУЩЕН диалог " + dialogId + " (companionId == null)");
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                android.util.Log.e("MYLOG", "onCancelled: " + error.getMessage());
            }
        });

        newChatButton.setOnClickListener(v -> showUsersDialog());
    }

    private class DialogAdapter extends BaseAdapter {
        @Override
        public int getCount() { return dialogs.size(); }
        @Override
        public Dialog getItem(int position) { return dialogs.get(position); }
        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_dialog, parent, false);
            }
            Dialog d = getItem(position);

            TextView name = convertView.findViewById(R.id.companionName);
            TextView lastMsg = convertView.findViewById(R.id.lastMessage);
            TextView lastTime = convertView.findViewById(R.id.lastTime);

            name.setText(d.companionId);
            lastMsg.setText(d.lastMessage);

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            lastTime.setText(sdf.format(new Date(d.lastTime)));

            convertView.setOnClickListener(v -> {
                android.util.Log.d("MYLOG", "Клик по диалогу: companionId=" + d.companionId);
                Intent intent = new Intent(MainActivity.this, ChatActivity.class);
                intent.putExtra("companionId", d.companionId);
                startActivity(intent);
            });

            return convertView;
        }
    }

    private void showUsersDialog() {
        DatabaseReference usersRef = FirebaseDatabase.getInstance()
                .getReference(UserStaticInfo.USERS_PROFILE_INFO);

        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<String> uids = new ArrayList<>();
                List<String> names = new ArrayList<>();

                for (DataSnapshot child : snapshot.getChildren()) {
                    String uid = child.getKey();
                    if (uid.equals(myUid)) continue; // пропускаем себя
                    String name = child.child(UserStaticInfo.NAME).getValue(String.class);
                    uids.add(uid);
                    names.add(name != null ? name : uid);
                }

                if (uids.isEmpty()) {
                    android.widget.Toast.makeText(MainActivity.this, "Нет других пользователей", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }

                new android.app.AlertDialog.Builder(MainActivity.this)
                        .setTitle("Выберите собеседника")
                        .setItems(names.toArray(new String[0]), (dialog, which) -> {
                            String companionId = uids.get(which);
                            String dialogId = myUid.compareTo(companionId) < 0
                                    ? myUid + "_" + companionId
                                    : companionId + "_" + myUid;

                            DatabaseReference chatsRef = FirebaseDatabase.getInstance().getReference("Chats");
                            chatsRef.child(myUid).child(dialogId).child("companionId").setValue(companionId);
                            chatsRef.child(myUid).child(dialogId).child("lastMessage").setValue("");
                            chatsRef.child(myUid).child(dialogId).child("lastTime").setValue(0);

                            chatsRef.child(companionId).child(dialogId).child("companionId").setValue(myUid);
                            chatsRef.child(companionId).child(dialogId).child("lastMessage").setValue("");
                            chatsRef.child(companionId).child(dialogId).child("lastTime").setValue(0);

                            // Открываем ChatActivity
                            Intent intent = new Intent(MainActivity.this, ChatActivity.class);
                            intent.putExtra("companionId", companionId);
                            startActivity(intent);
                        })
                        .show();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }
}