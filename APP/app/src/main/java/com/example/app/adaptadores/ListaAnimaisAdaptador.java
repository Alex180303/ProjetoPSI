package com.example.app.adaptadores;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageButton;

import androidx.recyclerview.widget.RecyclerView;

import com.example.app.R;
import com.example.app.databinding.ActivityAnimalBinding;
import com.example.app.modelo.Animal;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

// ListaAnimaisAdaptador.java
// Liga a lista de Animal ao RecyclerView: cria um cartão por animal,
// trata do clique (abre o anúncio) e do coração (favoritos).
public class ListaAnimaisAdaptador extends RecyclerView.Adapter<ListaAnimaisAdaptador.ViewHolder> {

    // o adaptador só avisa do clique; quem decide o que fazer é o fragmento
    public interface OnAnimalClickListener {
        void onAnimalClick(Animal animal);
    }

    private final ArrayList<Animal> animais;
    private final OnAnimalClickListener listener;
    public static final String FAVORITOS = "FAVORITOS";
    // cada email tem a sua lista de favoritos
    public static String chaveFavoritos(SharedPreferences prefs) {
        return FAVORITOS + "_" + prefs.getString("EMAIL", "");
    }

    public ListaAnimaisAdaptador(ArrayList<Animal> animais, OnAnimalClickListener listener) {
        this.animais = animais;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        ActivityAnimalBinding binding = ActivityAnimalBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Animal animal = animais.get(position);
        holder.update(animal);

        // clique no cartão
        holder.itemView.setOnClickListener(v -> listener.onAnimalClick(animal));

        // favoritos
        SharedPreferences prefs = holder.itemView.getContext()
                .getSharedPreferences("app", Context.MODE_PRIVATE);
        String idTexto = String.valueOf(animal.getId());

        // desenha o coração conforme o animal já é favorito ou não
        atualizarCoracao(holder.binding.btnFavorito,
                prefs.getStringSet(chaveFavoritos(prefs), new HashSet<>()).contains(idTexto));

        holder.binding.btnFavorito.setOnClickListener(v -> {
            // copia o conjunto, porque o original não pode ser alterado diretamente
            Set<String> favoritos = new HashSet<>(prefs.getStringSet(chaveFavoritos(prefs), new HashSet<>()));
            boolean agoraFavorito;
            if (favoritos.contains(idTexto)) {
                favoritos.remove(idTexto);
                agoraFavorito = false;
            } else {
                favoritos.add(idTexto);
                agoraFavorito = true;
            }
            prefs.edit().putStringSet(chaveFavoritos(prefs), favoritos).apply();
            atualizarCoracao(holder.binding.btnFavorito, agoraFavorito);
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

        private final ActivityAnimalBinding binding;

        public ViewHolder(ActivityAnimalBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void update(Animal animal) {
            binding.txtTitulo.setText(animal.getNome());
            binding.txtRaca.setText(animal.getRaca() + " • " + animal.getIdade());
            binding.txtLocalizacao.setText(animal.getLocalizacao());
        }
    }
}