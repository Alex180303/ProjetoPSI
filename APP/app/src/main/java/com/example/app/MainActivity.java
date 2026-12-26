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
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.app.adapters.ListaAnimaisAdaptador;
import com.example.app.modelo.Animal;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String URL_ANIMAIS = "http://10.0.2.2/projetoPSI/APP/petpanion_api/animais.php";
    private RecyclerView recyclerViewAnimais;
    private ListaAnimaisAdaptador adaptador;
    private ArrayList<Animal> animais = new ArrayList<>();
    private static final String URL_FILTROS = "http://10.0.2.2/projetoPSI/APP/petpanion_api/filtros.php";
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

        recyclerViewAnimais = findViewById(R.id.recyclerViewAnimais);
        recyclerViewAnimais.setLayoutManager(new LinearLayoutManager(this));
        adaptador = new ListaAnimaisAdaptador(animais);
        recyclerViewAnimais.setAdapter(adaptador);

        especieSpinner = findViewById(R.id.especieSpinner);
        porteSpinner = findViewById(R.id.porteSpinner);
        idadeSpinner = findViewById(R.id.idadeSpinner);
        sexoSpinner = findViewById(R.id.sexoSpinner);
        localidadeSpinner = findViewById(R.id.localidadeSpinner);

        carregarFiltros();
        carregarAnimais();
    }

    private void carregarAnimais() {
        String url = URL_ANIMAIS + "?especie=" + valor(especieSpinner)
                + "&porte=" + valor(porteSpinner)
                + "&idade=" + valor(idadeSpinner)
                + "&sexo=" + valor(sexoSpinner)
                + "&localidade=" + valor(localidadeSpinner);

        JsonArrayRequest pedido = new JsonArrayRequest(Request.Method.GET, url, null,
                resposta -> {
                    try {
                        animais.clear();
                        for (int i = 0; i < resposta.length(); i++) {
                            JSONObject o = resposta.getJSONObject(i);
                            animais.add(new Animal(o.getInt("id"), o.getString("nome"),
                                    o.getString("raca"), o.getString("idade"),
                                    o.getString("localidade")));
                        }
                        adaptador.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Toast.makeText(this, "Resposta inválida do servidor", Toast.LENGTH_LONG).show();
                    }
                },
                erro -> Toast.makeText(this, "Erro: " + erro.toString(), Toast.LENGTH_LONG).show());

        Volley.newRequestQueue(this).add(pedido);
    }

    // Pede as opções à API e preenche cada spinner
    private void carregarFiltros() {
        JsonObjectRequest pedido = new JsonObjectRequest(Request.Method.GET, URL_FILTROS, null,
                resposta -> {
                    try {
                        preencher(especieSpinner, "Espécie", resposta.getJSONArray("especies"));
                        preencher(porteSpinner, "Porte", resposta.getJSONArray("portes"));
                        preencher(idadeSpinner, "Idade", resposta.getJSONArray("idades"));
                        preencher(sexoSpinner, "Sexo", resposta.getJSONArray("sexos"));
                        preencher(localidadeSpinner, "Localidade", resposta.getJSONArray("localidades"));
                    } catch (JSONException e) {
                        Toast.makeText(this, "Resposta inválida do servidor", Toast.LENGTH_LONG).show();
                    }
                },
                erro -> Toast.makeText(this, "Erro: " + erro.toString(), Toast.LENGTH_LONG).show());

        Volley.newRequestQueue(this).add(pedido);
    }

    // Mete as opções num spinner; a primeira é o título (serve de "sem filtro")
    private void preencher(Spinner spinner, String titulo, JSONArray opcoes) throws JSONException {
        ArrayList<String> lista = new ArrayList<>();
        lista.add(titulo);
        for (int i = 0; i < opcoes.length(); i++) {
            lista.add(opcoes.getString(i));
        }
        ArrayAdapter<String> adaptadorSpinner =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, lista);
        spinner.setAdapter(adaptadorSpinner);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                carregarAnimais();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }
    private String valor(Spinner spinner) {
        if (spinner.getSelectedItemPosition() <= 0) return "";
        return Uri.encode(spinner.getSelectedItem().toString());
    }
}
