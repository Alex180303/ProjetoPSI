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

import com.example.app.databinding.ActivityPedirAdocaoBinding;
import com.example.app.modelo.SingletonAnimais;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class PedirAdocaoActivity extends AppCompatActivity {

    public static final String ANIMAL_ID = "com.example.app.ANIMAL_ID";
    private ActivityPedirAdocaoBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityPedirAdocaoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.etNome.getEditText().setText(getSharedPreferences("app", MODE_PRIVATE).getString("NOME", ""));
        binding.etEmailPerfil.getEditText().setText(getSharedPreferences("app", MODE_PRIVATE).getString("EMAIL", ""));
        binding.etData.getEditText().setText(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date()));
        binding.etData.setEnabled(false); // a data não se edita
    }

    public void cancelarPedido(View view) {
        finish();
    }

    public void submeterPedido(View view) {
        int animalId = getIntent().getIntExtra(ANIMAL_ID, -1);
        if (animalId <= 0) {
            Toast.makeText(this, "Abre o pedido a partir do anúncio de um animal", Toast.LENGTH_LONG).show();
            return;
        }

        view.setEnabled(false); // evita dois cliques seguidos

        Map<String, String> dados = new HashMap<>();
        dados.put("email", getSharedPreferences("app", MODE_PRIVATE).getString("EMAIL", ""));
        dados.put("animal_id", String.valueOf(animalId));

        SingletonAnimais.getInstance(this).postAPI(this, "adocao.php", dados, (sucesso, json) -> {
            if (!sucesso) {
                view.setEnabled(true);
                return;
            }
            Toast.makeText(this, json.optString("message"), Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, MainActivity.class)
                    .putExtra(MainActivity.SEPARADOR, R.id.nav_meusPedidos)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
            finish();
        });
    }
}