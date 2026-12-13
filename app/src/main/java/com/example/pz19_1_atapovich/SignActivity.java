package com.example.pz19_1_atapovich;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.TabHost;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SignActivity extends AppCompatActivity {

    public static final String APP_PREFERENCES = "mysettings";
    public static final String LOGIN = "login";
    public static final String PASSWORD = "password";

    private EditText LoginTextView, PasswordTextView;
    private EditText NewLoginTextView, NewPasswordTextView,
            NewAgeTextView, NewNameTextView, NewStateTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sign_activity);
        Init();
        CheckSignInInfo();
    }

    private void Init() {
        TabHost tabHost = findViewById(R.id.tabHost);
        tabHost.setup();

        TabHost.TabSpec tabSpec = tabHost.newTabSpec("tag1");
        tabSpec.setContent(R.id.tabSignIn);
        tabSpec.setIndicator("Вход");
        tabHost.addTab(tabSpec);

        tabSpec = tabHost.newTabSpec("tag2");
        tabSpec.setContent(R.id.tabSignUp);
        tabSpec.setIndicator("Регистрация");
        tabHost.addTab(tabSpec);

        tabHost.setCurrentTab(0);

        LoginTextView = findViewById(R.id.LoginTextView);
        PasswordTextView = findViewById(R.id.PasswordTextView);

        NewLoginTextView = findViewById(R.id.NewLoginTextView);
        NewPasswordTextView = findViewById(R.id.NewPasswordTextView);
        NewAgeTextView = findViewById(R.id.NewAgeTextView);
        NewNameTextView = findViewById(R.id.NewNameTextView);
        NewStateTextView = findViewById(R.id.NewStateTextView);
    }

    private void CheckSignInInfo() {
        SharedPreferences sp = getSharedPreferences(APP_PREFERENCES, Context.MODE_PRIVATE);
        String login = sp.getString(LOGIN, "");
        String password = sp.getString(PASSWORD, "");
        LoginTextView.setText(login);
        PasswordTextView.setText(password);
    }

    public void SignIn(View view) { SignIn(); }

    public void SignIn() {
        if (EditTextNoNullWithAnimation(LoginTextView)
                & EditTextNoNullWithAnimation(PasswordTextView)) {

            String login = LoginTextView.getText().toString();

            FirebaseDatabase database = FirebaseDatabase.getInstance();
            DatabaseReference myRef = database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO);

            myRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    Object value = dataSnapshot.child(login)
                            .child(UserStaticInfo.PASSWORD).getValue();

                    if (value != null) {
                        if (value.toString().equals(getPassword())) {
                            Object profileObj = dataSnapshot.child(login)
                                    .child(UserStaticInfo.PROFILE_ID).getValue();
                            if (profileObj != null) {
                                goNext(profileObj.toString(), login, getPassword());
                            } else {
                                CantSignIn();
                            }
                        } else {
                            CantSignIn();
                        }
                    } else {
                        CantSignIn();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) { }
            });
        }
    }

    public void SignUp(View view) {
        if (EditTextNoNullWithAnimation(NewLoginTextView)
                & EditTextNoNullWithAnimation(NewPasswordTextView)
                & EditTextNoNullWithAnimation(NewNameTextView)
                & EditTextNoNullWithAnimation(NewStateTextView)) {

            FirebaseDatabase database1 = FirebaseDatabase.getInstance();
            DatabaseReference myRef = database1.getReference(UserStaticInfo.USERS_SIGN_IN_INFO)
                    .child(getNewLogin());

            myRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (!dataSnapshot.child(UserStaticInfo.PASSWORD).exists()) {
                        FirebaseDatabase database = FirebaseDatabase.getInstance();
                        String id = database.getReference(UserStaticInfo.USERS_PROFILE_INFO)
                                .push().getKey();
                        String login = getNewLogin();

                        database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO)
                                .child(login).child(UserStaticInfo.PASSWORD).setValue(getNewPassword());
                        database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO)
                                .child(login).child(UserStaticInfo.PROFILE_ID).setValue(id);

                        database.getReference(UserStaticInfo.USERS_PROFILE_INFO)
                                .child(id).child(UserStaticInfo.AGE).setValue(getNewAge());
                        database.getReference(UserStaticInfo.USERS_PROFILE_INFO)
                                .child(id).child(UserStaticInfo.NAME).setValue(getNewName());
                        database.getReference(UserStaticInfo.USERS_PROFILE_INFO)
                                .child(id).child(UserStaticInfo.STATE).setValue(getNewState());

                        goNext(id, login, getNewPassword());
                    } else {
                        Toast.makeText(SignActivity.this,
                                getResources().getText(R.string.UserExistMessage),
                                Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) { }
            });
        }
    }

    private void goNext(String profileId, String login, String password) {
        Transform.SaveUser(
                getSharedPreferences(APP_PREFERENCES, Context.MODE_PRIVATE),
                login, password);
        UserStaticInfo.profileId = profileId;

        Intent intent = new Intent(SignActivity.this, LoadedUserDataActivity.class);
        startActivity(intent);
        finish();
    }

    private void CantSignIn() {
        Toast.makeText(SignActivity.this, "Неверный логин или пароль",
                Toast.LENGTH_SHORT).show();
    }

    private String getPassword() { return PasswordTextView.getText().toString(); }

    private boolean EditTextNoNullWithAnimation(EditText animationTextView) {
        boolean NoNullText = StringNotNull(animationTextView.getText().toString());
        Animation animation = AnimationUtils.loadAnimation(
                SignActivity.this, R.anim.error_edit);
        if (!NoNullText) animationTextView.startAnimation(animation);
        return NoNullText;
    }

    private boolean StringNotNull(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private String getNewLogin() { return NewLoginTextView.getText().toString(); }
    private String getNewPassword() { return NewPasswordTextView.getText().toString(); }

    private int getNewAge() {
        try {
            return Transform.parseIntOrDefault(NewAgeTextView.getText().toString(), 0);
        } catch (Exception e) { return 0; }
    }

    private String getNewName() { return NewNameTextView.getText().toString(); }
    private String getNewState() { return NewStateTextView.getText().toString(); }
}