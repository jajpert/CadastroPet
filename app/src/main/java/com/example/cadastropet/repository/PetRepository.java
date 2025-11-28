package com.example.cadastropet.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.cadastropet.dao.PetDao;
import com.example.cadastropet.database.AppDatabase;
import com.example.cadastropet.model.Pet;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PetRepository {

    private final PetDao dao;

    public PetRepository(Context context) {
        dao = AppDatabase.getInstance(context).petDao();
    }

    public long insert(Pet pet) {
        Future<Long> f = Executors.newSingleThreadExecutor().submit(() -> dao.insert(pet));
        try {
            return f.get();
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    public LiveData<List<Pet>> getPetsByUser(int userId) {
        return dao.getPetsByUser(userId);
    }

    public boolean update(Pet pet) {
        Future<Boolean> f = Executors.newSingleThreadExecutor().submit(() -> {
            dao.update(pet);
            return true;
        });
        try {
            return f.get();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(Pet pet) {
        Future<Boolean> f = Executors.newSingleThreadExecutor().submit(() -> {
            dao.delete(pet);
            return true;
        });
        try {
            return f.get();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
