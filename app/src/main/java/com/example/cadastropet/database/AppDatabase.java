package com.example.cadastropet.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.cadastropet.dao.PetDao;
import com.example.cadastropet.dao.UserDao;
import com.example.cadastropet.model.Pet;
import com.example.cadastropet.model.User;

@Database(entities = {User.class, Pet.class}, version = 4)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract UserDao userDao();
    public abstract PetDao petDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "cadastro_pet.db")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
