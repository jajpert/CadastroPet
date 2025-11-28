package com.example.cadastropet.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.example.cadastropet.repository.UserRepository;

public class AuthViewModel extends AndroidViewModel {

    private final UserRepository repository;

    public AuthViewModel(@NonNull Application application) {
        super(application);
        repository = new UserRepository(application);
    }

    public int getUserIdByEmail(String email) {
        return repository.getUserIdByEmail(email);
    }

    public boolean register(String name, String email, String password) {
        return repository.register(name, email, password);
    }

    public boolean login(String email, String password) {
        return repository.login(email, password);
    }
}
