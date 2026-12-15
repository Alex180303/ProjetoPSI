package com.example.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app.databinding.ActivityLoginBinding;

import org.json.JSONObject;               //  para ler a resposta da API

import java.io.OutputStream;              //  para enviar os dados
import java.net.HttpURLConnection;        //  ligação ao servidor
import java.net.URL;                      //  endereço da API
import java.net.URLEncoder;               //  prepara o texto para enviar
import java.util.Scanner;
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
        Intent intent= new Intent(this, MainActivity.class);
        getSharedPreferences("app", MODE_PRIVATE)
                .edit()
                .putString("EMAIL", email)
                .apply();

        intent.putExtra("EMAIL", email);
        startActivity(intent);
        finish();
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
