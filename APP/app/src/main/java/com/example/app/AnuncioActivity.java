package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AnuncioActivity extends AppCompatActivity {

    public static final String ID = "com.example.app.ID";
    private static final String TAG = "AnuncioActivity";
    private static final String URL_ANIMAL = "http://10.0.2.2/projetoPSI/APP/petpanion_api/animal.php?id=";

    private TextView txtTitulo, txtRaca, txtLocalizacao;
    private RequestQueue requestQueue;
    private int animalId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_anuncio);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        requestQueue = Volley.newRequestQueue(this);

        txtTitulo = findViewById(R.id.txt_titulo);
        txtRaca = findViewById(R.id.txt_raca);
        txtLocalizacao = findViewById(R.id.txt_localizacao);

        configurarNavegacao();

        animalId = getIntent().getIntExtra(ID, -1);
        if (animalId <= 0) {
            Toast.makeText(this, "Anúncio inválido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        carregarAnimal(animalId);
    }

    private void configurarNavegacao() {
        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        nav.setSelectedItemId(R.id.nav_main);

        nav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_main) {
                abrirDestino(MainActivity.class);
                return true;
            } else if (itemId == R.id.nav_publicar) {
                abrirDestino(PublicarActivity.class);
                return true;
            } else if (itemId == R.id.nav_prefile) { // Confirma se no XML é nav_profile
                abrirDestino(PerfilActivity.class);
                return true;
            }
            return false;
        });

        nav.setOnItemReselectedListener(item -> {
            if (item.getItemId() == R.id.nav_main) {
                abrirDestino(MainActivity.class);
            }
        });
    }

    private void abrirDestino(Class<?> destino) {
        Intent intent = new Intent(this, destino);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    public void onClickFichaClinica(View view) {
        Intent intent = new Intent(this, FichaClinicaActivity.class);
        intent.putExtra(FichaClinicaActivity.ID, animalId);
        startActivity(intent);
    }

    public void onClickPedirAdocao(View view) {
        Intent intent = new Intent(this, PedirAdocaoActivity.class);
        intent.putExtra(ID, animalId);
        startActivity(intent);
    }

    private void carregarAnimal(int id) {
        String url = URL_ANIMAL + id;

        JsonObjectRequest pedido = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                resposta -> {
                    String nome = resposta.optString("nome", "Sem nome");
                    String raca = resposta.optString("raca", "Raça desconhecida");
                    String idade = resposta.optString("idade", "");
                    String localidade = resposta.optString("localidade", "Localização indisponível");

                    txtTitulo.setText(nome);
                    txtRaca.setText(idade.isEmpty() ? raca : raca + " • " + idade);
                    txtLocalizacao.setText(localidade);
                },
                erro -> {
                    Log.e(TAG, "Erro ao carregar animal", erro);
                    Toast.makeText(this, "Não foi possível carregar o anúncio", Toast.LENGTH_LONG).show();
                }
        );

        pedido.setTag(TAG);
        requestQueue.add(pedido);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (requestQueue != null) {
            requestQueue.cancelAll(TAG);
        }
    }
}