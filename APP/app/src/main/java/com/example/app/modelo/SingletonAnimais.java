package com.example.app.modelo;

import android.content.Context;
import android.net.Uri;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.app.modelo.Animal;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import com.android.volley.toolbox.StringRequest;
import java.util.HashMap;
import java.util.Map;
import android.net.Uri;
public class SingletonAnimais {

    public static final String BASE_URL = "http://10.0.2.2/projetoPSI/APP/petpanion_api/";
    private static SingletonAnimais INSTANCE = null;
    private static RequestQueue volleyQueue = null;
    private AnimaisListener animaisListener;
    public RequestQueue getQueue() { return volleyQueue; }

    // a Activity implementa isto para receber a lista quando a API responder
    public interface AnimaisListener {
        void onAnimaisCarregados(ArrayList<Animal> animais);
    }

    public static synchronized SingletonAnimais getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = new SingletonAnimais();
            volleyQueue = Volley.newRequestQueue(context.getApplicationContext());
        }
        return INSTANCE;
    }

    private SingletonAnimais() { }

    public void setAnimaisListener(AnimaisListener listener) {
        this.animaisListener = listener;
    }

    // parametros: por exemplo "sexo=Fêmea&porte=Médio" ou "ids=5,8"
    public void getAnimaisAPI(Context context, String parametros) {
        JsonArrayRequest pedido = new JsonArrayRequest(Request.Method.GET,
                BASE_URL + "animais.php?" + parametros, null,
                resposta -> {
                    ArrayList<Animal> lista = new ArrayList<>();
                    try {
                        for (int i = 0; i < resposta.length(); i++) {
                            JSONObject o = resposta.getJSONObject(i);
                            lista.add(new Animal(o.getInt("id"), o.getString("nome"),
                                    o.getString("raca"), o.getString("idade"),
                                    o.getString("localidade")));
                        }
                    } catch (JSONException e) {
                        Toast.makeText(context, "Resposta inválida do servidor", Toast.LENGTH_LONG).show();
                    }
                    if (animaisListener != null) animaisListener.onAnimaisCarregados(lista);
                },
                erro -> Toast.makeText(context, "Não foi possível ligar ao servidor", Toast.LENGTH_LONG).show());

        volleyQueue.add(pedido);
    }

    public interface PedidosListener {
        void onPedidosCarregados(ArrayList<Pedido> pedidos);
    }
    private PedidosListener pedidosListener;

    public void setPedidosListener(PedidosListener listener) {
        this.pedidosListener = listener;
    }

    public void getPedidosAPI(Context context, String email) {
        JsonArrayRequest pedido = new JsonArrayRequest(Request.Method.GET,
                BASE_URL + "pedidos.php?email=" + Uri.encode(email), null,
                resposta -> {
                    ArrayList<Pedido> lista = new ArrayList<>();
                    try {
                        for (int i = 0; i < resposta.length(); i++) {
                            JSONObject o = resposta.getJSONObject(i);
                            lista.add(new Pedido(o.getInt("id"), o.getString("animal"),
                                    o.getString("data_submissao"), o.getString("estado")));
                        }
                    } catch (JSONException e) {
                        Toast.makeText(context, "Resposta inválida do servidor", Toast.LENGTH_LONG).show();
                    }
                    if (pedidosListener != null) pedidosListener.onPedidosCarregados(lista);
                },
                erro -> Toast.makeText(context, "Não foi possível ligar ao servidor", Toast.LENGTH_LONG).show());

        volleyQueue.add(pedido);
    }

    public interface PerfilListener {
        void onNomeGuardado();
    }
    private PerfilListener perfilListener;

    public void setPerfilListener(PerfilListener listener) {
        this.perfilListener = listener;
    }

    public void guardarNomeAPI(Context context, String email, String nome) {
        StringRequest pedido = new StringRequest(Request.Method.POST, BASE_URL + "perfil.php",
                resposta -> {
                    try {
                        JSONObject json = new JSONObject(resposta);
                        Toast.makeText(context, json.getString("message"), Toast.LENGTH_SHORT).show();
                        if (json.getBoolean("success") && perfilListener != null) {
                            perfilListener.onNomeGuardado();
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
}