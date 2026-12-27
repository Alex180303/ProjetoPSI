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

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.app.databinding.ActivityLoginBinding;
import com.example.app.modelo.SingletonAnimais;

import org.json.JSONObject;               //  para ler a resposta da API
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.app.modelo.SingletonAnimais;
import java.util.HashMap;
import java.util.Map;
import java.io.OutputStream;              //  para enviar os dados
import java.net.HttpURLConnection;        //  ligação ao servidor
import java.net.URL;                      //  endereço da API
import java.net.URLEncoder;               //  prepara o texto para enviar
import java.util.HashMap;
import java.util.Map;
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
        final String emailFinal = email, passwordFinal = password;

        StringRequest pedido = new StringRequest(Request.Method.POST,
                SingletonAnimais.BASE_URL + "login.php",
                resposta -> {
                    try {
                        JSONObject json = new JSONObject(resposta);
                        if (!json.getBoolean("success")) {
                            Toast.makeText(this, json.getString("message"), Toast.LENGTH_LONG).show();
                            return;
                        }
                        Sessao.nome = json.getString("nome");
                        getSharedPreferences("app", MODE_PRIVATE).edit()
                                .putString("EMAIL", json.getString("email"))
                                .putString("NOME", Sessao.nome)
                                .apply();
                        startActivity(new Intent(this, MainActivity.class));
                        finish();
                    } catch (org.json.JSONException e) {
                        Toast.makeText(this, "Resposta inválida do servidor", Toast.LENGTH_LONG).show();
                    }
                },
                erro -> Toast.makeText(this, "Não foi possível ligar ao servidor", Toast.LENGTH_LONG).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> dados = new HashMap<>();
                dados.put("email", emailFinal);
                dados.put("password", passwordFinal);
                return dados;
            }
        };
        SingletonAnimais.getInstance(this).getQueue().add(pedido);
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
