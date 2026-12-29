package com.example.app.modelo;

import android.content.Context;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.app.listeners.AnimaisListener;
import com.example.app.listeners.DadosListener;
import com.example.app.listeners.LoginListener;
import com.example.app.listeners.PedidosListener;
import com.example.app.listeners.PerfilListener;
import com.example.app.listeners.RespostaListener;
import com.example.app.utils.AnimalJsonParser;
import com.example.app.utils.LoginJsonParser;
import com.example.app.utils.PedidoJsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
public class SingletonAnimais {

    public static final String API_URL = "http://10.0.2.2/ProjetoPSI/platAnimais/backend/web/api/";
    private static SingletonAnimais INSTANCE = null;
    private static RequestQueue volleyQueue = null;
    private ArrayList<Animal> animais = new ArrayList<>();
    private ArrayList<Pedido> pedidos = new ArrayList<>();

    public RequestQueue getQueue() { return volleyQueue; }


    public static synchronized SingletonAnimais getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = new SingletonAnimais();
            volleyQueue = Volley.newRequestQueue(context.getApplicationContext());
        }
        return INSTANCE;
    }

    private Map<String, String> authHeaders(Context context) {
        Map<String, String> headers = new HashMap<>();
        String token = context.getSharedPreferences("app", Context.MODE_PRIVATE).getString("TOKEN", "");
        if (!token.isEmpty()) headers.put("Authorization", "Bearer " + token);
        return headers;
    }

    public void loginAPI(String email, String password, Context context, LoginListener listener) {
        if (!PedidoJsonParser.isConnectionInternet(context)) {
            Toast.makeText(context, "Não tem ligação", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            JSONObject body = new JSONObject();
            body.put("email", email);
            body.put("password", password);

            JsonObjectRequest req = new JsonObjectRequest(Request.Method.POST, API_URL + "auth/login", body,
                    response -> {
                        try {
                            LoginJsonParser.parserJsonLogin(response, listener);
                        } catch (JSONException e) { // sem token: o login falhou
                            Toast.makeText(context, response.optString("message"), Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> Toast.makeText(context, "Erro ao efetuar login", Toast.LENGTH_SHORT).show());
            volleyQueue.add(req);
        } catch (JSONException e) {
            Toast.makeText(context, "Erro ao criar JSON", Toast.LENGTH_SHORT).show();
        }
    }

    // parametros: por exemplo "sexo=Fêmea&porte=Médio" ou "ids=5,8"
    public void getAnimaisAPI(Context context, String parametros, AnimaisListener listener) {
        JsonArrayRequest req = new JsonArrayRequest(Request.Method.GET,
                API_URL + "animal?" + parametros, null,
                response -> {
                    ArrayList<Animal> lista = AnimalJsonParser.parserJsonAnimais(response);
                    if (!parametros.startsWith("ids=")) { // não guardar só os favoritos
                        animais = lista;
                    }
                    listener.onRefreshListaAnimais(lista);
                },
                error -> Toast.makeText(context, "Não foi possível ligar ao servidor", Toast.LENGTH_SHORT).show());
        volleyQueue.add(req);
    }

    public void getPedidosAPI(Context context, String email, PedidosListener listener) {
        if (!PedidoJsonParser.isConnectionInternet(context)) {
            Toast.makeText(context, "Não tem ligação", Toast.LENGTH_SHORT).show();
            return;
        }
        String token = context.getSharedPreferences("app", Context.MODE_PRIVATE).getString("TOKEN", "");
        JsonArrayRequest req = new JsonArrayRequest(Request.Method.GET, API_URL + "pedido", null,
                response -> {
                    pedidos = PedidoJsonParser.parserJsonPedidos(response);
                    listener.onRefreshListaPedidos(getPedidos());
                },
                error -> Toast.makeText(context, "Não foi possível obter os pedidos", Toast.LENGTH_SHORT).show()) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };
        volleyQueue.add(req);
    }
    public void guardarNomeAPI(Context context, String email, String nome, PerfilListener listener) {
        StringRequest pedido = new StringRequest(Request.Method.POST, API_URL + "app/perfil",
                resposta -> {
                    try {
                        JSONObject json = new JSONObject(resposta);
                        Toast.makeText(context, json.getString("message"), Toast.LENGTH_SHORT).show();
                        if (json.getBoolean("success")) {
                            listener.onNomeGuardado();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(context, "Resposta inválida do servidor", Toast.LENGTH_SHORT).show();
                    }
                },
                erro -> Toast.makeText(context, "Não foi possível ligar ao servidor", Toast.LENGTH_SHORT).show()) {
            @Override
            public Map<String, String> getHeaders() {
                return authHeaders(context);
            }
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> dados = new HashMap<>();
                dados.put("email", email);
                dados.put("nome", nome);
                return dados;
            }
        };
        volleyQueue.add(pedido);
    }

    // login, registo e adoção
    public void postAPI(Context context, String ficheiro, Map<String, String> dados, RespostaListener listener) {
        if (!PedidoJsonParser.isConnectionInternet(context)) {
            Toast.makeText(context, "Não tem ligação", Toast.LENGTH_SHORT).show();
            listener.onResposta(false, null);
            return;
        }
        // o login traz o endereço completo (Yii); os restantes usam os .php antigos
        String url = API_URL + ficheiro;
        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean sucesso = json.optBoolean("success");
                        if (!sucesso) Toast.makeText(context, json.optString("message"), Toast.LENGTH_LONG).show();
                        listener.onResposta(sucesso, json);
                    } catch (JSONException e) {
                        android.util.Log.e("API", url + " | " + response);
                        Toast.makeText(context, "Resposta inválida do servidor", Toast.LENGTH_SHORT).show();
                        listener.onResposta(false, null);
                    }
                },
                error -> {
                    String codigo = error.networkResponse == null ? "sem resposta"
                            : String.valueOf(error.networkResponse.statusCode);
                    android.util.Log.e("API", url + " | " + codigo + " | " + error);
                    Toast.makeText(context, "Erro: " + codigo, Toast.LENGTH_LONG).show();
                    listener.onResposta(false, null);
                }) {
            @Override
            public Map<String, String> getHeaders() {
                return authHeaders(context);
            }
            @Override
            protected Map<String, String> getParams() {
                return dados;
            }
        };
        req.setRetryPolicy(new DefaultRetryPolicy(5000, 0, 1f)); // não repete o pedido
        volleyQueue.add(req);
    }

    // filtros, anúncio e ficha clínica
    public void getDadosAPI(Context context, String caminho, DadosListener listener) {
        JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET, API_URL + caminho, null,
                response -> listener.onRefreshDados(response),
                error -> Toast.makeText(context, "Não foi possível ligar ao servidor", Toast.LENGTH_SHORT).show());
        volleyQueue.add(req);
    }

    public ArrayList<Animal> getAnimais() {
        return new ArrayList<>(animais);
    }

    public Animal getAnimal(int id) {
        for (Animal animal : animais)
            if (animal.getId() == id)
                return animal;
        return null;
    }

    public ArrayList<Pedido> getPedidos() {
        return new ArrayList<>(pedidos);
    }

    public void limparPedidos() {
        pedidos.clear();
    }
}