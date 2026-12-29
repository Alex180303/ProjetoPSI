package com.example.app;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.app.databinding.ActivityFichaClinicaBinding;
import com.example.app.modelo.SingletonAnimais;

public class FichaClinicaActivity extends AppCompatActivity {

    public static final String ID = "com.example.app.ANIMAL_ID";

    private ActivityFichaClinicaBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityFichaClinicaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Navegacao.configurar(this, binding.bottomNavigation, R.id.nav_main, false);

        carregarFicha(getIntent().getIntExtra(ID, -1));
    }

    private void carregarFicha(int id) {
        SingletonAnimais.getInstance(this).getDadosAPI(this, "ficha_clinica.php?animal_id=" + id, dados -> {
            binding.txtNomeAnimal.setText(dados.optString("nome"));
            binding.txtRacaIdade.setText(dados.optString("raca") + " • " + dados.optString("idade"));
            binding.btnVacinacao.setText(dados.optString("vacinacao"));
            binding.btnDesparasitacao.setText(dados.optString("desparasitacao"));
            binding.btnEsterilizacao.setText(dados.optString("esterilizacao"));
            binding.txtHistorico.setText(dados.optString("historico_medico"));
        });
    }
}