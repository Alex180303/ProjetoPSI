package com.example.app.listeners;

import com.example.app.modelo.Pedido;
import java.util.ArrayList;

public interface PedidosListener {
    void onRefreshListaPedidos(ArrayList<Pedido> pedidos);
}
