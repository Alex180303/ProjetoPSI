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

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.app.modelo.SingletonAnimais;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class PedirAdocaoActivity extends AppCompatActivity {
    public static final String ANIMAL_ID = "com.example.app.ANIMAL_ID";
    private static final String URL_ADOCAO = SingletonAnimais.BASE_URL + "adocao.php";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pedir_adocao);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        TextInputLayout etNome = findViewById(R.id.etNome);
        TextInputLayout etEmail = findViewById(R.id.etEmailPerfil);
        TextInputLayout etData = findViewById(R.id.etData);

        String nome = getSharedPreferences("app", MODE_PRIVATE).getString("NOME", "");
        etNome.getEditText().setText(nome);

// email: guardado nas SharedPreferences quando fizeste login
        String email = getSharedPreferences("app", MODE_PRIVATE).getString("EMAIL", "");
        etEmail.getEditText().setText(email);

// data de hoje, por exemplo 27/12/2026
        String hoje = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        etData.getEditText().setText(hoje);
        etData.setEnabled(false); // a data não se edita
    }

    public void cancelarPedido(View botao2){
        Intent intent = new Intent(this, AnuncioActivity.class);
        startActivity(intent);
    }
    // Envia o pedido para o adocao.php e, se correr bem, vai para a lista de pedidos
    public void submeterPedido(View view) {
        int animalId = getIntent().getIntExtra(ANIMAL_ID, -1);
        if (animalId <= 0) {
            Toast.makeText(this, "Abre o pedido a partir do anúncio de um animal", Toast.LENGTH_LONG).show();
            return;
        }
        String email = getSharedPreferences("app", MODE_PRIVATE).getString("EMAIL", "");

        view.setEnabled(false); // evita dois cliques seguidos

        StringRequest pedido = new StringRequest(Request.Method.POST, URL_ADOCAO,
                resposta -> {
                    try {
                        JSONObject json = new JSONObject(resposta);
                        Toast.makeText(this, json.getString("message"), Toast.LENGTH_LONG).show();
                        if (json.getBoolean("success")) {
                            startActivity(new Intent(this, PedidosActivity.class));
                            finish(); // o botão "voltar" não regressa a este formulário
                        } else {
                            view.setEnabled(true);
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "Resposta inválida do servidor", Toast.LENGTH_LONG).show();
                        view.setEnabled(true);
                    }
                },
                erro -> {
                    Toast.makeText(this, "Não foi possível ligar ao servidor", Toast.LENGTH_LONG).show();
                    view.setEnabled(true);
                }) {
            // os dados que vão para o PHP (chegam lá em $_POST)
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> dados = new HashMap<>();
                dados.put("email", email);
                dados.put("animal_id", String.valueOf(animalId));
                return dados;
            }
        };

        pedido.setRetryPolicy(new DefaultRetryPolicy(5000, 0, 1f)); // não repete (evita pedidos duplicados)
        SingletonAnimais.getInstance(this).getQueue().add(pedido);
    }
}