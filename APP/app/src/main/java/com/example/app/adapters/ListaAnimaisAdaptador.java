package com.example.app.adapters;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.app.AnuncioActivity;
import com.example.app.R;
import com.example.app.modelo.Animal;
import java.util.ArrayList;

public class ListaAnimaisAdaptador extends RecyclerView.Adapter<ListaAnimaisAdaptador.ViewHolder> {

    private ArrayList<Animal> animais;

    public ListaAnimaisAdaptador(ArrayList<Animal> animais) {
        this.animais = animais;
    }
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_animal, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Animal animal = animais.get(position);
        holder.update(animal);
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), AnuncioActivity.class);
            intent.putExtra(AnuncioActivity.ID, animal.getId());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return animais.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private TextView txtTitulo, txtRaca, txtLocalizacao;

        public ViewHolder(View itemView) {
            super(itemView);
            txtTitulo = itemView.findViewById(R.id.txt_titulo);
            txtRaca = itemView.findViewById(R.id.txt_raca);
            txtLocalizacao = itemView.findViewById(R.id.txt_localizacao);
        }

        public void update(Animal animal) {
            txtTitulo.setText(animal.getNome());
            txtRaca.setText(animal.getRaca() + " • " + animal.getIdade());
            txtLocalizacao.setText(animal.getLocalizacao());
        }
    }
}
