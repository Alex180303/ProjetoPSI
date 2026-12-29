package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.app.databinding.ActivityAnuncioBinding;
import com.example.app.modelo.SingletonAnimais;

public class AnuncioActivity extends AppCompatActivity {

    public static final String ID = "com.example.app.ID";

    private ActivityAnuncioBinding binding;
    private int animalId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityAnuncioBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Navegacao.configurar(this, binding.bottomNavigation, R.id.nav_main, false);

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
        SingletonAnimais.getInstance(this).getDadosAPI(this, "app/animal?id=" + id, dados -> {
            String raca = dados.optString("raca", "Raça desconhecida");
            String idade = dados.optString("idade", "");
            binding.txtTitulo.setText(dados.optString("nome", "Sem nome"));
            binding.txtRaca.setText(idade.isEmpty() ? raca : raca + " • " + idade);
            binding.txtLocalizacao.setText(dados.optString("localidade", "Localização indisponível"));
        });
    }
}