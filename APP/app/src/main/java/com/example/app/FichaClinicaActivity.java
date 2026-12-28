package com.example.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.app.modelo.SingletonAnimais;
import com.google.android.material.bottomnavigation.BottomNavigationView;
public class FichaClinicaActivity extends AppCompatActivity {

    public static final String ID = "com.example.app.ANIMAL_ID";

    private TextView txtNome, txtRacaIdade, txtHistorico;
    private Button btnVacinacao, btnDesparasitacao, btnEsterilizacao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ficha_clinica);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        Navegacao.configurar(this, nav, R.id.nav_main, false);

        txtNome = findViewById(R.id.txt_nome_animal);
        txtRacaIdade = findViewById(R.id.txt_raca_idade);
        txtHistorico = findViewById(R.id.txt_historico);
        btnVacinacao = findViewById(R.id.btn_vacinacao);
        btnDesparasitacao = findViewById(R.id.btn_desparasitacao);
        btnEsterilizacao = findViewById(R.id.btn_esterilizacao);

        carregarFicha(getIntent().getIntExtra(ID, -1));
    }

    private void carregarFicha(int id) {
        SingletonAnimais.getInstance(this).getDadosAPI(this, "ficha_clinica.php?animal_id=" + id, dados -> {
            txtNome.setText(dados.optString("nome"));
            txtRacaIdade.setText(dados.optString("raca") + " • " + dados.optString("idade"));
            btnVacinacao.setText(dados.optString("vacinacao"));
            btnDesparasitacao.setText(dados.optString("desparasitacao"));
            btnEsterilizacao.setText(dados.optString("esterilizacao"));
            txtHistorico.setText(dados.optString("historico_medico"));
        });
    }
}