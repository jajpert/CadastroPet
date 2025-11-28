package com.example.cadastropet.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cadastropet.R;
import com.example.cadastropet.adapter.PetAdapter;
import com.example.cadastropet.model.Pet;
import com.example.cadastropet.viewmodel.PetViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class PetsActivity extends AppCompatActivity implements PetAdapter.OnPetActionListener {

    private static final int REQ_ADD = 1001;
    private static final int REQ_EDIT = 1002;

    private RecyclerView recycler;
    private PetAdapter adapter;
    private PetViewModel viewModel;

    private int userId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pets);

        userId = getIntent().getIntExtra("user_id", -1);

        recycler = findViewById(R.id.recyclerPets);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        adapter = new PetAdapter(this, new ArrayList<>(), this);
        recycler.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(PetViewModel.class);

        viewModel.getPetsByUser(userId).observe(this, pets -> {
            adapter.updateList(pets);
        });

        FloatingActionButton fab = findViewById(R.id.fabAddPet);
        fab.setOnClickListener(v -> {
            Intent i = new Intent(this, EditPetActivity.class);
            i.putExtra("user_id", userId);
            startActivityForResult(i, REQ_ADD);
        });
    }

    @Override
    public void onEdit(Pet pet) {
        Intent i = new Intent(this, EditPetActivity.class);
        i.putExtra("pet_id", pet.getId());
        i.putExtra("pet_nome", pet.getNome());
        i.putExtra("pet_foto", pet.getFotoUri());
        i.putExtra("user_id", userId);
        startActivityForResult(i, REQ_EDIT);
    }

    @Override
    public void onDelete(Pet pet) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir pet")
                .setMessage("Deseja excluir " + pet.getNome() + "?")
                .setPositiveButton("Sim", (dialog, which) -> {
                    viewModel.deletePet(pet);
                })
                .setNegativeButton("Não", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }
}
