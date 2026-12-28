package com.example.app.modelo;

import android.content.Context;
import android.net.Uri;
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
import com.example.app.listeners.PedidosListener;
import com.example.app.listeners.PerfilListener;
import com.example.app.listeners.RespostaListener;
import com.example.app.utils.AnimalJsonParser;
import com.example.app.utils.PedidoJsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class SingletonAnimais {

    public static final String BASE_URL = "http://10.0.2.2/projetoPSI/APP/petpanion_api/";
    private static SingletonAnimais INSTANCE = null;
    private static RequestQueue volleyQueue = null;
    private AnimaisListener animaisListener;
    public RequestQueue getQueue() { return volleyQueue; }


    public static synchronized SingletonAnimais getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = new SingletonAnimais();
            volleyQueue = Volley.newRequestQueue(context.getApplicationContext());
        }
        return INSTANCE;
    }


    // parametros: por exemplo "sexo=Fêmea&porte=Médio" ou "ids=5,8"
    public void getAnimaisAPI(Context context, String parametros, AnimaisListener listener) {
        JsonArrayRequest req = new JsonArrayRequest(Request.Method.GET,
                BASE_URL + "animais.php?" + parametros, null,
                response -> listener.onRefreshListaAnimais(AnimalJsonParser.parserJsonAnimais(response)),
                error -> Toast.makeText(context, "Não foi possível ligar ao servidor", Toast.LENGTH_SHORT).show());
        volleyQueue.add(req);
    }

    public void getPedidosAPI(Context context, String email, PedidosListener listener) {
        if (!PedidoJsonParser.isConnectionInternet(context)) {
            Toast.makeText(context, "Não tem ligação", Toast.LENGTH_SHORT).show();
            return;
        }
        JsonArrayRequest req = new JsonArrayRequest(Request.Method.GET,
                BASE_URL + "pedidos.php?email=" + Uri.encode(email), null,
                response -> listener.onRefreshListaPedidos(PedidoJsonParser.parserJsonPedidos(response)),
                error -> Toast.makeText(context, "Não foi possível ligar ao servidor", Toast.LENGTH_SHORT).show());
        volleyQueue.add(req);
    }
    public void guardarNomeAPI(Context context, String email, String nome, PerfilListener listener) {
        StringRequest pedido = new StringRequest(Request.Method.POST, BASE_URL + "perfil.php",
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
        StringRequest req = new StringRequest(Request.Method.POST, BASE_URL + ficheiro,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean sucesso = json.optBoolean("success");
                        if (!sucesso) Toast.makeText(context, json.optString("message"), Toast.LENGTH_LONG).show();
                        listener.onResposta(sucesso, json);
                    } catch (JSONException e) {
                        Toast.makeText(context, "Resposta inválida do servidor", Toast.LENGTH_SHORT).show();
                        listener.onResposta(false, null);
                    }
                },
                error -> {
                    Toast.makeText(context, "Não foi possível ligar ao servidor", Toast.LENGTH_SHORT).show();
                    listener.onResposta(false, null);
                }) {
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
        JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET, BASE_URL + caminho, null,
                response -> listener.onRefreshDados(response),
                error -> Toast.makeText(context, "Não foi possível ligar ao servidor", Toast.LENGTH_SHORT).show());
        volleyQueue.add(req);
    }
}