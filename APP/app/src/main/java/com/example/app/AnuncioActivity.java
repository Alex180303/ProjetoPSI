package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.app.modelo.SingletonAnimais;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AnuncioActivity extends AppCompatActivity {

    public static final String ID = "com.example.app.ID";

    private TextView txtTitulo, txtRaca, txtLocalizacao;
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

        txtTitulo = findViewById(R.id.txt_titulo);
        txtRaca = findViewById(R.id.txt_raca);
        txtLocalizacao = findViewById(R.id.txt_localizacao);

        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        Navegacao.configurar(this, nav, R.id.nav_main, false);

        animalId = getIntent().getIntExtra(ID, -1);
        if (animalId <= 0) {
            Toast.makeText(this, "Anúncio inválido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        carregarAnimal(animalId);
    }

    public void onClickFichaClinica(View view) {
        Intent intent = new Intent(this, FichaClinicaActivity.class);
        intent.putExtra(FichaClinicaActivity.ID, animalId);
        startActivity(intent);
    }

    public void onClickPedirAdocao(View view) {
        Intent intent = new Intent(this, PedirAdocaoActivity.class);
        intent.putExtra(PedirAdocaoActivity.ANIMAL_ID, animalId);
        startActivity(intent);
    }

    private void carregarAnimal(int id) {
        SingletonAnimais.getInstance(this).getDadosAPI(this, "animal.php?id=" + id, dados -> {
            String raca = dados.optString("raca", "Raça desconhecida");
            String idade = dados.optString("idade", "");
            txtTitulo.setText(dados.optString("nome", "Sem nome"));
            txtRaca.setText(idade.isEmpty() ? raca : raca + " • " + idade);
            txtLocalizacao.setText(dados.optString("localidade", "Localização indisponível"));
        });
    }
}