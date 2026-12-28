package com.example.app.listeners;

import org.json.JSONObject;

public interface RespostaListener {
    void onResposta(boolean sucesso, JSONObject json);
}