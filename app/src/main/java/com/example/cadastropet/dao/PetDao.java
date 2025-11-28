package com.example.cadastropet.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.cadastropet.model.Pet;

import java.util.List;

@Dao
public interface PetDao {

    @Insert
    long insert(Pet pet);

    @Query("SELECT * FROM pets WHERE userId = :userId ORDER BY id DESC")
    LiveData<List<Pet>> getPetsByUser(int userId);

    @Update
    void update(Pet pet);

    @Delete
    void delete(Pet pet);
}
