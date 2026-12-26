package com.example.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;

// FichaClinicaActivity.java
// Recebe o id do animal, pede a ficha à API (ficha_clinica.php) e preenche o ecrã.
public class FichaClinicaActivity extends AppCompatActivity {

    public static final String ID = "com.example.app.ANIMAL_ID";
    private static final String URL_FICHA = "http://10.0.2.2/projetoPSI/APP/petpanion_api/ficha_clinica.php?animal_id=";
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

        txtNome = findViewById(R.id.txt_nome_animal);
        txtRacaIdade = findViewById(R.id.txt_raca_idade);
        txtHistorico = findViewById(R.id.txt_historico);
        btnVacinacao = findViewById(R.id.btn_vacinacao);
        btnDesparasitacao = findViewById(R.id.btn_desparasitacao);
        btnEsterilizacao = findViewById(R.id.btn_esterilizacao);

        int animalId = getIntent().getIntExtra(ID, -1);
        carregarFicha(animalId);
    }

    private void carregarFicha(int id) {
        JsonObjectRequest pedido = new JsonObjectRequest(Request.Method.GET, URL_FICHA + id, null,
                resposta -> {
                    try {
                        txtNome.setText(resposta.getString("nome"));
                        txtRacaIdade.setText(resposta.getString("raca") + " • " + resposta.getString("idade"));
                        btnVacinacao.setText(resposta.getString("vacinacao"));
                        btnDesparasitacao.setText(resposta.getString("desparasitacao"));
                        btnEsterilizacao.setText(resposta.getString("esterilizacao"));
                        txtHistorico.setText(resposta.getString("historico_medico"));
                    } catch (JSONException e) {
                        Toast.makeText(this, "Resposta inválida do servidor", Toast.LENGTH_LONG).show();
                    }
                },
                erro -> Toast.makeText(this, "Erro: " + erro.toString(), Toast.LENGTH_LONG).show());

        Volley.newRequestQueue(this).add(pedido);
    }
}