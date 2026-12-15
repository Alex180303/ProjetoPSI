package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;            // NOVO (Volley)
import com.android.volley.Request;                       // NOVO (Volley)
import com.android.volley.toolbox.StringRequest;         // NOVO (Volley)
import com.android.volley.toolbox.Volley;                // NOVO (Volley)
import com.example.app.databinding.ActivitySignupBinding;

import org.json.JSONObject;                              // NOVO: para ler a resposta

import java.util.HashMap;                                // NOVO: para os dados a enviar
import java.util.Map;                                    // NOVO

public class SignupActivity extends AppCompatActivity {

    // Endereço do register.php (10.0.2.2 é o teu PC, visto pelo emulador)
    private static final String URL_REGISTO = "http://10.0.2.2/projetoPSI/APP/petpanion_api/register.php";
    private ActivitySignupBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
    }

    public void onClickCriarConta(View view) {
        String email = "";
        String password = "";
        String confirmar = "";
        String nome = "";
        String username = "";

        if (binding.etEmail.getEditText() != null) {
            email = binding.etEmail.getEditText().getText().toString().trim();
        }
        if (binding.etPassword.getEditText() != null) {
            password = binding.etPassword.getEditText().getText().toString();
        }
        if (binding.etConfirmarPassword.getEditText() != null) {
            confirmar = binding.etConfirmarPassword.getEditText().getText().toString();
        }
        if (binding.etNome.getEditText() != null) {
            nome = binding.etNome.getEditText().getText().toString().trim();
        }
        if (binding.etUsername.getEditText() != null) {
            username = binding.etUsername.getEditText().getText().toString().trim();
        }

        // Limpa os erros anteriores
        binding.etUsername.setError(null);
        binding.etNome.setError(null);
        binding.etEmail.setError(null);
        binding.etPassword.setError(null);
        binding.etConfirmarPassword.setError(null);

        if (username.isEmpty()) {
            binding.etUsername.setError("Username inválido");
            return;
        }
        if (!isNomeValido(nome)) {
            binding.etNome.setError("Nome inválido");
            return;
        }
        if (!isEmailValido(email)) {
            binding.etEmail.setError("Email inválido");
            return;
        }
        if (!isPasswordValido(password)) {
            binding.etPassword.setError("Password inválida");
            return;
        }
        if (!password.equals(confirmar)) {
            binding.etConfirmarPassword.setError("As passwords não coincidem");
            return;
        }

        // Tudo certo: envia os dados para o servidor
        criarConta(username, nome, email, password);
    }

    // NOVO: envia os dados para o register.php usando o Volley
    private void criarConta(String username, String nome, String email, String password) {
        binding.btnRegistar.setEnabled(false); // evita dois cliques seguidos

        // 1. Se o servidor responder: lê a resposta
        StringRequest pedido = new StringRequest(Request.Method.POST, URL_REGISTO,
                resposta -> {
                    try {
                        JSONObject json = new JSONObject(resposta);
                        if (json.getBoolean("success")) {
                            contaCriada(nome, email);
                        } else {
                            mostrarErro(json.getString("message"));
                        }
                    } catch (Exception e) {
                        mostrarErro("Resposta inválida do servidor");
                    }
                },
                // 2. Se não conseguir ligar ao servidor
                erro -> mostrarErro("Não foi possível ligar ao servidor")
        ) {
            // 3. Os dados que vão ser enviados (o PHP recebe-os em $_POST)
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> dados = new HashMap<>();
                dados.put("username", username);
                dados.put("nome", nome);
                dados.put("email", email);
                dados.put("password", password);
                return dados;
            }
        };

        // Espera até 5 segundos e não repete o pedido (evita criar a conta duas vezes)
        pedido.setRetryPolicy(new DefaultRetryPolicy(5000, 0, 1f));

        // Envia o pedido
        Volley.newRequestQueue(this).add(pedido);
    }

    // NOVO: a conta foi criada, entra na app
    private void contaCriada(String nome, String email) {
        Toast.makeText(this, "Conta criada com sucesso", Toast.LENGTH_SHORT).show();

        Sessao.nome = nome;
        getSharedPreferences("app", MODE_PRIVATE)
                .edit()
                .putString("EMAIL", email)
                .putString("NOME", nome)
                .apply();

        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    // NOVO: mostra o erro e volta a ativar o botão
    private void mostrarErro(String mensagem) {
        binding.btnRegistar.setEnabled(true);
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show();
    }

    public boolean isNomeValido(String nome) {
        if (nome == null)
            return false;
        return nome.length() > 1;
    }

    public boolean isEmailValido(String email) {
        if (email == null)
            return false;
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public boolean isPasswordValido(String pass) {
        if (pass == null)
            return false;
        return pass.length() > 4;
    }

    public void onClickEntrar(View view) {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}