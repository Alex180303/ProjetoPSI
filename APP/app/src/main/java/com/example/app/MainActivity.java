package com.example.app;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.app.adapters.ListaAnimaisAdaptador;
import com.example.app.modelo.Animal;
import com.example.app.modelo.SingletonAnimais;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;

// MainActivity.java
// Ecrã inicial: mostra a lista de animais (RecyclerView) e os filtros (Spinners).
public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerViewAnimais;
    private ListaAnimaisAdaptador adaptador;
    private ArrayList<Animal> animais = new ArrayList<>();
    private Spinner especieSpinner, porteSpinner, idadeSpinner, sexoSpinner, localidadeSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        Navegacao.configurar(this, nav, R.id.nav_main);
        setTitle("Petpanion");

        // lista de animais
        recyclerViewAnimais = findViewById(R.id.recyclerViewAnimais);
        recyclerViewAnimais.setLayoutManager(new LinearLayoutManager(this));
        adaptador = new ListaAnimaisAdaptador(animais);
        recyclerViewAnimais.setAdapter(adaptador);

        // spinners (têm de ser encontrados antes de carregarFiltros e carregarAnimais)
        especieSpinner = findViewById(R.id.especieSpinner);
        porteSpinner = findViewById(R.id.porteSpinner);
        idadeSpinner = findViewById(R.id.idadeSpinner);
        sexoSpinner = findViewById(R.id.sexoSpinner);
        localidadeSpinner = findViewById(R.id.localidadeSpinner);

        carregarFiltros();
        carregarAnimais();
    }

    // Pede os animais ao Singleton, enviando os filtros escolhidos
    private void carregarAnimais() {
        SingletonAnimais.getInstance(this).getAnimaisAPI(this,
                "especie=" + valor(especieSpinner)
                        + "&porte=" + valor(porteSpinner)
                        + "&idade=" + valor(idadeSpinner)
                        + "&sexo=" + valor(sexoSpinner)
                        + "&localidade=" + valor(localidadeSpinner));
    }

    // Devolve a opção escolhida num spinner (vazio se for o título, ou seja, sem filtro)

    @Override
    protected void onResume() {
        super.onResume();
        // quando o Singleton recebe os animais da API, atualiza a lista
        SingletonAnimais.getInstance(this).setAnimaisListener(lista -> {
            animais.clear();
            animais.addAll(lista);
            adaptador.notifyDataSetChanged();
        });
    }
    private String valor(Spinner spinner) {
        if (spinner.getSelectedItemPosition() <= 0) return "";
        return Uri.encode(spinner.getSelectedItem().toString());
    }

    // Pede as opções dos spinners à API (filtros.php) e preenche-os
    private void carregarFiltros() {
        JsonObjectRequest pedido = new JsonObjectRequest(Request.Method.GET,
                SingletonAnimais.BASE_URL + "filtros.php", null,
                resposta -> {
                    try {
                        preencher(especieSpinner, "Espécie", resposta.getJSONArray("especies"));
                        preencher(porteSpinner, "Porte", resposta.getJSONArray("portes"));
                        preencher(idadeSpinner, "Idade", resposta.getJSONArray("idades"));
                        preencher(sexoSpinner, "Sexo", resposta.getJSONArray("sexos"));
                        preencher(localidadeSpinner, "Local", resposta.getJSONArray("localidades"));
                    } catch (JSONException e) {
                        Toast.makeText(this, "Resposta inválida do servidor", Toast.LENGTH_LONG).show();
                    }
                },
                erro -> Toast.makeText(this, "Não foi possível ligar ao servidor", Toast.LENGTH_LONG).show());

        SingletonAnimais.getInstance(this).getQueue().add(pedido);
    }

    // Mete as opções num spinner; a primeira é o título (serve de "sem filtro").
    // Quando se escolhe uma opção, a lista é pedida outra vez com o filtro.
    private void preencher(Spinner spinner, String titulo, JSONArray opcoes) throws JSONException {
        ArrayList<String> lista = new ArrayList<>();
        lista.add(titulo);
        for (int i = 0; i < opcoes.length(); i++) {
            lista.add(opcoes.getString(i));
        }
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, lista));

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                carregarAnimais();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }
}