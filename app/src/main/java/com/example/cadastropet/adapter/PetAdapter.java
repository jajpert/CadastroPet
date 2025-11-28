package com.example.cadastropet.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cadastropet.R;
import com.example.cadastropet.model.Pet;

import java.util.List;

public class PetAdapter extends RecyclerView.Adapter<PetAdapter.PetViewHolder> {

    public interface OnPetActionListener {
        void onEdit(Pet pet);
        void onDelete(Pet pet);
    }

    private final Context context;
    private List<Pet> lista;
    private final OnPetActionListener listener;

    public PetAdapter(Context context, List<Pet> lista, OnPetActionListener listener) {
        this.context = context;
        this.lista = lista;
        this.listener = listener;
    }

    public void updateList(List<Pet> novaLista) {
        this.lista = novaLista;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_pet, parent, false);
        return new PetViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PetViewHolder holder, int position) {
        Pet pet = lista.get(position);
        holder.txtNome.setText(pet.getNome());

        if (pet.getFotoUri() != null && !pet.getFotoUri().isEmpty()) {
            try {
                holder.imgPet.setImageURI(Uri.parse(pet.getFotoUri()));
            } catch (Exception e) {
                holder.imgPet.setImageResource(R.mipmap.ic_launcher);
            }
        } else {
            holder.imgPet.setImageResource(R.mipmap.ic_launcher);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(pet);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onDelete(pet);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return lista == null ? 0 : lista.size();
    }

    static class PetViewHolder extends RecyclerView.ViewHolder {
        TextView txtNome;
        ImageView imgPet;

        public PetViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNome = itemView.findViewById(R.id.txtPetNome);
            imgPet = itemView.findViewById(R.id.imgPet);
        }
    }
}
