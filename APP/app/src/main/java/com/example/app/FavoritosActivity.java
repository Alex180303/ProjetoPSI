package com.example.app;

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
import androidx.recyclerview.widget.RecyclerView;

import com.example.app.adaptadores.ListaAnimaisAdaptador;
import com.example.app.listeners.AnimaisListener;
import com.example.app.modelo.Animal;
import com.example.app.modelo.SingletonAnimais;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
// Lê os ids dos favoritos (SharedPreferences) e pede esses animais ao Singleton
public class FavoritosActivity extends AppCompatActivity implements AnimaisListener {

    private ArrayList<Animal> animais = new ArrayList<>();
    private ListaAnimaisAdaptador adaptador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favoritos);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        Navegacao.configurar(this, nav, R.id.nav_prefile, false);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewFavoritos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adaptador = new ListaAnimaisAdaptador(animais);
        recyclerView.setAdapter(adaptador);
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarFavoritos(); // também atualiza a lista se desmarcaste algum favorito
    }

    private void carregarFavoritos() {
        SharedPreferences prefs = getSharedPreferences("app", MODE_PRIVATE);
        Set<String> favoritos = prefs.getStringSet(ListaAnimaisAdaptador.FAVORITOS, new HashSet<>());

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
}