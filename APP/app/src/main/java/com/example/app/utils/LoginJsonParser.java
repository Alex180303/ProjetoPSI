package com.example.app.utils;

import com.example.app.listeners.LoginListener;
import org.json.JSONException;
import org.json.JSONObject;

public class LoginJsonParser {
    public static void parserJsonLogin(JSONObject json, LoginListener listener) throws JSONException {
        listener.onValidateLogin(json.getString("token"), json.getString("nome"), json.getString("email"));
    }
}