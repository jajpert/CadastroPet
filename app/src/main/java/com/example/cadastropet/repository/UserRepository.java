package com.example.cadastropet.repository;

import android.content.Context;

import com.example.cadastropet.dao.UserDao;
import com.example.cadastropet.database.AppDatabase;
import com.example.cadastropet.model.User;
import com.example.cadastropet.util.HashUtil;

import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class UserRepository {

    private final UserDao userDao;

    public UserRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.userDao = db.userDao();
    }

    public int getUserIdByEmail(String email) {
        Future<Integer> future = Executors.newSingleThreadExecutor().submit(() -> {
            User user = userDao.findByEmail(email);
            return user != null ? user.getId() : -1;
        });

        try {
            return future.get();
        } catch (Exception e) {
            return -1;
        }
    }


    public boolean register(String name, String email, String password) {

        Future<Boolean> future = Executors.newSingleThreadExecutor().submit(() -> {

            User existing = userDao.findByEmail(email);
            if (existing != null) return false;

            String hash = HashUtil.sha256(password);
            User user = new User(name, email, hash);

            userDao.insert(user);
            return true;
        });

        try {
            return future.get();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean login(String email, String password) {

        Future<Boolean> future = Executors.newSingleThreadExecutor().submit(() -> {

            User user = userDao.findByEmail(email);
            if (user == null) return false;

            String hash = HashUtil.sha256(password);
            return user.getPasswordHash().equals(hash);
        });

        try {
            return future.get();
        } catch (Exception e) {
            return false;
        }
    }
}
