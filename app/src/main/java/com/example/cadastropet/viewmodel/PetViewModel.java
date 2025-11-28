package com.example.cadastropet.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.cadastropet.model.Pet;
import com.example.cadastropet.repository.PetRepository;

import java.util.List;

public class PetViewModel extends AndroidViewModel {

    private final PetRepository repository;

    public PetViewModel(@NonNull Application application) {
        super(application);
        repository = new PetRepository(application);
    }

    public long insert(Pet pet) {
        return repository.insert(pet);
    }

    public boolean updatePet(Pet pet) {
        return repository.update(pet);
    }

    public boolean deletePet(Pet pet) {
        return repository.delete(pet);
    }

    public LiveData<List<Pet>> getPetsByUser(int userId) {
        return repository.getPetsByUser(userId);
    }
}
