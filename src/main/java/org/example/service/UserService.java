package org.example.service;

import org.example.model.Account;
import org.example.model.User;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    private final AccountService accountService;
    private Map<Integer, User> users = new HashMap<>();
    private int userId = 1;

    public UserService(@Lazy AccountService accountService) {
        this.accountService = accountService;
    }

    public User createUser(String login) {
        for (User user: users.values()) {
            if (user.getLogin().equals(login)) {
                throw new IllegalArgumentException("Пользователь с таким логином уже существует");
            }
        }
        User newUser = new User(userId, login, new ArrayList<>());
        users.put(userId, newUser);
        accountService.createAccount(userId);
        userId++;
        return newUser;
    }

    public boolean findById(int userId) {
        return users.containsKey(userId);
    }

    public void printAllUsers() {
        for (User user: users.values()) {
            System.out.println(user);
        }
    }

    public User getUserById(int userId) {
        return users.get(userId);
    }
}
