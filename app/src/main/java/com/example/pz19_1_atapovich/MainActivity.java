package com.example.pz19_1_atapovich;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    public static MainActivity instance;
    public static UserListAdapter userListAdapter;

    ListView listView;
    Context context;
    LayoutInflater layoutInflater;
    List<User> users = UserStaticInfo.users;

    FrameLayout UserPanel;
    TextView NameTextView, StateTextView, AgeTextView;

    int positionActiveUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        instance = this;
        new UserStaticInfo();
        Init();
    }

    private void Init() {
        UserPanel = findViewById(R.id.userPanel);
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);

        listView = findViewById(R.id.listView);
        context = this;
        layoutInflater = LayoutInflater.from(context);

        userListAdapter = new UserListAdapter();
        listView.setAdapter(userListAdapter);
    }

    public void BackToList(View view) { UserVisibility(false); }

    public void EditUser(View view) {
        GoToUserProfile(positionActiveUser);
    }

    private void UserVisibility(boolean visible) {
        UserPanel.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    public void InitPanel(User item) {
        NameTextView.setText(item.getName());
        StateTextView.setText(item.getState());
        AgeTextView.setText(String.valueOf(item.getAge()));
    }

    public void GoToUserProfile(int position) {
        Intent intent = new Intent(context, UserActivity.class);
        intent.putExtra("position", position);
        startActivity(intent);
    }

    public static void UpdateListAndUserPanel(User user) {
        userListAdapter.notifyDataSetChanged();
        if (instance != null) instance.InitPanel(user);
    }

    public static class UserListAdapter extends BaseAdapter {
        @Override
        public int getCount() { return MainActivity.instance.users.size(); }

        @Override
        public User getItem(int position) { return MainActivity.instance.users.get(position); }

        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(final int position, View currentView, ViewGroup parent) {
            MainActivity act = MainActivity.instance;

            User currentUser = getItem(position);
            currentView = act.layoutInflater.inflate(R.layout.item_user, parent, false);

            TextView nameView = currentView.findViewById(R.id.NameTextView);
            TextView stateView = currentView.findViewById(R.id.StateTextView);
            FrameLayout StateRound = currentView.findViewById(R.id.StateRound);

            nameView.setText(currentUser.getName());
            stateView.setText(currentUser.getState());

            switch (currentUser.getStateSignal()) {
                case 0: StateRound.setBackgroundResource(R.drawable.back_offline); break;
                case 1: StateRound.setBackgroundResource(R.drawable.back_online); break;
                case 2: StateRound.setBackgroundResource(R.drawable.back_departed); break;
            }

            currentView.setOnClickListener(v -> {
                act.positionActiveUser = position;
                act.InitPanel(getItem(position));
                act.UserVisibility(true);
            });

            return currentView;
        }
    }
}