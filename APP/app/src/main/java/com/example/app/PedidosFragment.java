package com.example.app;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app.adaptadores.ListaPedidosAdaptador;
import com.example.app.listeners.PedidosListener;
import com.example.app.modelo.Pedido;
import com.example.app.modelo.SingletonAnimais;

import java.util.ArrayList;

public class PedidosFragment extends Fragment implements PedidosListener {
    private ArrayList<Pedido> pedidos = new ArrayList<>();
    private ListaPedidosAdaptador adaptador;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pedidos, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewPedidos);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adaptador = new ListaPedidosAdaptador(pedidos);
        recyclerView.setAdapter(adaptador);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        String email = requireContext().getSharedPreferences("app", Context.MODE_PRIVATE)
                .getString("EMAIL", "");
        SingletonAnimais.getInstance(requireContext()).getPedidosAPI(requireContext(), email, this);
    }

    @Override
    public void onRefreshListaPedidos(ArrayList<Pedido> lista) {
        pedidos.clear();
        pedidos.addAll(lista);
        adaptador.notifyDataSetChanged();
    }
}