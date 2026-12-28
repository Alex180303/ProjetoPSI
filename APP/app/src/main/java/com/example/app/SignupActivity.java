package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app.databinding.ActivitySignupBinding;
import com.example.app.modelo.SingletonAnimais;

import java.util.HashMap;
import java.util.Map;

public class SignupActivity extends AppCompatActivity {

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

        criarConta(username, nome, email, password);
    }

    // envia os dados para o register.php através do Singleton
    private void criarConta(String username, String nome, String email, String password) {
        binding.btnRegistar.setEnabled(false); // evita dois cliques seguidos

        Map<String, String> dados = new HashMap<>();
        dados.put("username", username);
        dados.put("nome", nome);
        dados.put("email", email);
        dados.put("password", password);

        SingletonAnimais.getInstance(this).postAPI(this, "register.php", dados, (sucesso, json) -> {
            if (sucesso) contaCriada(nome, email);
            else binding.btnRegistar.setEnabled(true);
        });
    }

    // a conta foi criada, entra na app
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

    public boolean isNomeValido(String nome) {
        return nome != null && nome.length() > 1;
    }

    public boolean isEmailValido(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public boolean isPasswordValido(String pass) {
        return pass != null && pass.length() > 4;
    }

    public void onClickEntrar(View view) {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}