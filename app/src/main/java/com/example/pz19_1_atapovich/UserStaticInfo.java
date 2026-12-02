package com.example.pz19_1_atapovich;

import java.util.ArrayList;
import java.util.List;

public class UserStaticInfo {
    public static List<User> users = new ArrayList<>();

    public UserStaticInfo() {
        if (users.size() == 0) AddUsersInList();
    }

    private void AddUsersInList() {
        users.add(new User("Кирилл", "Отдыхаю", 18, 0));
        users.add(new User("Влад", "Работаю", 20, 1));
        users.add(new User("Анна", "Отошел", 24, 2));
    }
}