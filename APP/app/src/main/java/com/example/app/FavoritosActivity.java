package com.example.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.app.adaptadores.ListaAnimaisAdaptador;
import com.example.app.databinding.ActivityFavoritosBinding;
import com.example.app.listeners.AnimaisListener;
import com.example.app.modelo.Animal;
import com.example.app.modelo.SingletonAnimais;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

// Lê os ids dos favoritos (SharedPreferences) e pede esses animais ao Singleton
public class FavoritosActivity extends AppCompatActivity
        implements AnimaisListener, ListaAnimaisAdaptador.OnAnimalClickListener {

    private ActivityFavoritosBinding binding;
    private final ArrayList<Animal> animais = new ArrayList<>();
    private ListaAnimaisAdaptador adaptador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityFavoritosBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Navegacao.configurar(this, binding.bottomNavigation, R.id.nav_prefile, false);

        binding.recyclerViewFavoritos.setLayoutManager(new LinearLayoutManager(this));
        adaptador = new ListaAnimaisAdaptador(animais, this);
        binding.recyclerViewFavoritos.setAdapter(adaptador);
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarFavoritos(); // também atualiza a lista se desmarcaste algum favorito
    }

    private void carregarFavoritos() {
        SharedPreferences prefs = getSharedPreferences("app", MODE_PRIVATE);
        Set<String> favoritos = prefs.getStringSet(ListaAnimaisAdaptador.chaveFavoritos(prefs), new HashSet<>());

        // sem favoritos não se faz o pedido (senão a API devolvia todos os animais)
        if (favoritos.isEmpty()) {
            animais.clear();
            adaptador.notifyDataSetChanged();
            Toast.makeText(this, "Ainda não tens favoritos", Toast.LENGTH_LONG).show();
            return;
        }

        SingletonAnimais.getInstance(this).getAnimaisAPI(this, "ids=" + TextUtils.join(",", favoritos), this);
    }

    @Override
    public void onRefreshListaAnimais(ArrayList<Animal> lista) {
        animais.clear();
        animais.addAll(lista);
        adaptador.notifyDataSetChanged();
    }

    @Override
    public void onAnimalClick(Animal animal) {
        Intent intent = new Intent(this, AnuncioActivity.class);
        intent.putExtra(AnuncioActivity.ID, animal.getId());
        startActivity(intent);
    }
}