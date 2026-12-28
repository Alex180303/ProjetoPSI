package com.example.app.listeners;

import com.example.app.modelo.Animal;
import java.util.ArrayList;

public interface AnimaisListener {
    void onRefreshListaAnimais(ArrayList<Animal> animais);
}