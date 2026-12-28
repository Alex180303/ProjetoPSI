package com.example.app.utils;

import com.example.app.modelo.Animal;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;

public class AnimalJsonParser {
    public static ArrayList<Animal> parserJsonAnimais(JSONArray response) {
        ArrayList<Animal> animais = new ArrayList<>();
        try {
            for (int i = 0; i < response.length(); i++) {
                JSONObject o = response.getJSONObject(i);
                animais.add(new Animal(o.getInt("id"), o.getString("nome"),
                        o.getString("raca"), o.getString("idade"),
                        o.getString("localidade")));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return animais;
    }
}