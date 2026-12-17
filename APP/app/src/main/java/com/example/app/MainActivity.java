package com.example.app;

import android.os.Bundle;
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
import com.android.volley.toolbox.Volley;
import com.example.app.adapters.ListaAnimaisAdaptador;
import com.example.app.modelo.Animal;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String URL_ANIMAIS = "http://10.0.2.2/projetoPSI/APP/petpanion_api/animais.php";
    private RecyclerView recyclerViewAnimais;
    private ListaAnimaisAdaptador adaptador;
    private ArrayList<Animal> animais = new ArrayList<>();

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
        carregarAnimais();
    }

    private void carregarAnimais() {
        JsonArrayRequest pedido = new JsonArrayRequest(Request.Method.GET, URL_ANIMAIS, null,
                resposta -> {
                    try {
                        for (int i = 0; i < resposta.length(); i++) {
                            JSONObject o = resposta.getJSONObject(i);
                            animais.add(new Animal(o.getInt("id"), o.getString("nome"),
                                    o.getString("raca"), o.getString("idade"),
                                    o.getString("localizacao")));
                        }
                        adaptador.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Toast.makeText(this, "Resposta inválida do servidor", Toast.LENGTH_LONG).show();
                    }
                },
                erro -> Toast.makeText(this, "Não foi possível ligar ao servidor", Toast.LENGTH_LONG).show());

        Volley.newRequestQueue(this).add(pedido);
    }
}