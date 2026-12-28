package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;


import com.example.app.databinding.ActivityLoginBinding;
import com.example.app.modelo.SingletonAnimais;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        //setContentView(R.layout.activity_login);
        //inicialização do ViewBinding
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
    }


    public void onClickLogin(View view) {
        //Acesso ao componente etEmail através do ViewBinding
        String email = "";
        String password = "";

        if (binding.etEmail.getEditText() != null) {
            email = binding.etEmail.getEditText().getText().toString();
        }
        if (binding.etPassword.getEditText() != null) {
            password = binding.etPassword.getEditText().getText().toString();
        }

        if (!isEmailValido(email)) {
            binding.etEmail.setError("Email inválido");
            return;
        }
        if (!isPasswordValido(password)) {
            binding.etPassword.setError("Password inválida");
            return;
        }
        //Toast.makeText(this, "Login efetuado com sucesso", Toast.LENGTH_SHORT).show();
        Map<String, String> dados = new HashMap<>();
        dados.put("email", email);
        dados.put("password", password);

        SingletonAnimais.getInstance(this).postAPI(this, "login.php", dados, (sucesso, json) -> {
            if (!sucesso) return;
            Sessao.nome = json.optString("nome");
            getSharedPreferences("app", MODE_PRIVATE).edit()
                    .putString("EMAIL", json.optString("email"))
                    .putString("NOME", Sessao.nome)
                    .apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }


    public boolean isEmailValido(String email){
        if(email==null)
            return false;
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }


    public boolean isPasswordValido(String pass){
        if(pass==null)
            return false;
        return pass.length()>4;
    }

    public void onClickEntrarSemLogin(View view){
        getSharedPreferences("app", MODE_PRIVATE).edit().remove("EMAIL").apply();
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    public void onClickRegistar(View view) {
        startActivity(new Intent(this, SignupActivity.class));
    }
}
