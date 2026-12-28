package com.example.app.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import com.example.app.modelo.Pedido;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;

public class PedidoJsonParser {
    public static ArrayList<Pedido> parserJsonPedidos(JSONArray response){
        ArrayList<Pedido> pedidos = new ArrayList<>();
        try {
            for (int i = 0; i < response.length(); i++) {
                JSONObject o = response.getJSONObject(i);
                pedidos.add(new Pedido(o.getInt("id"), o.getString("animal"),
                        o.getString("data_submissao"), o.getString("estado")));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return pedidos;
    }

    public static boolean isConnectionInternet(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }
}
