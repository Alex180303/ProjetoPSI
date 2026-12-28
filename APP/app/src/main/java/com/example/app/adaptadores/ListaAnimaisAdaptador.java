package com.example.app.adaptadores;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.app.AnuncioActivity;
import com.example.app.R;
import com.example.app.modelo.Animal;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

// ListaAnimaisAdaptador.java
// Liga a lista de Animal ao RecyclerView: cria um cartão por animal,
// trata do clique (abre o anúncio) e do coração (favoritos).
public class ListaAnimaisAdaptador extends RecyclerView.Adapter<ListaAnimaisAdaptador.ViewHolder> {

    private ArrayList<Animal> animais;
    public static final String FAVORITOS = "FAVORITOS";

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

        // clique no cartão: abre o anúncio
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), AnuncioActivity.class);
            intent.putExtra(AnuncioActivity.ID, animal.getId());
            v.getContext().startActivity(intent);
        });

        // favoritos
        SharedPreferences prefs = holder.itemView.getContext()
                .getSharedPreferences("app", Context.MODE_PRIVATE);
        String idTexto = String.valueOf(animal.getId());

        // desenha o coração conforme o animal já é favorito ou não
        atualizarCoracao(holder.btnFavorito,
                prefs.getStringSet(FAVORITOS, new HashSet<>()).contains(idTexto));

        holder.btnFavorito.setOnClickListener(v -> {
            // copia o conjunto, porque o original não pode ser alterado diretamente
            Set<String> favoritos = new HashSet<>(prefs.getStringSet(FAVORITOS, new HashSet<>()));
            boolean agoraFavorito;
            if (favoritos.contains(idTexto)) {
                favoritos.remove(idTexto);
                agoraFavorito = false;
            } else {
                favoritos.add(idTexto);
                agoraFavorito = true;
            }
            prefs.edit().putStringSet(FAVORITOS, favoritos).apply();
            atualizarCoracao(holder.btnFavorito, agoraFavorito);
        });
    }

    @Override
    public int getItemCount() {
        return animais.size();
    }

    private void atualizarCoracao(ImageButton botao, boolean favorito) {
        botao.setImageResource(favorito ? R.drawable.ic_favorito_cheio : R.drawable.ic_favorito_vazio);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private TextView txtTitulo, txtRaca, txtLocalizacao;
        public ImageButton btnFavorito;

        public ViewHolder(View itemView) {
            super(itemView);
            txtTitulo = itemView.findViewById(R.id.txt_titulo);
            txtRaca = itemView.findViewById(R.id.txt_raca);
            txtLocalizacao = itemView.findViewById(R.id.txt_localizacao);
            btnFavorito = itemView.findViewById(R.id.btn_favorito);
        }

        public void update(Animal animal) {
            txtTitulo.setText(animal.getNome());
            txtRaca.setText(animal.getRaca() + " • " + animal.getIdade());
            txtLocalizacao.setText(animal.getLocalizacao());
        }
    }
}