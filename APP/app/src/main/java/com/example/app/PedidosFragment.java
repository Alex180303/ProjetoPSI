package com.example.app;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app.adapters.ListaPedidosAdaptador;
import com.example.app.modelo.Pedido;
import com.example.app.modelo.SingletonAnimais;

import java.util.ArrayList;

public class PedidosFragment extends Fragment {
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
        SingletonAnimais.getInstance(requireContext()).setPedidosListener(lista -> {
            pedidos.clear();
            pedidos.addAll(lista);
            adaptador.notifyDataSetChanged();
        });
        String email = requireContext().getSharedPreferences("app", Context.MODE_PRIVATE)
                .getString("EMAIL", "");
        SingletonAnimais.getInstance(requireContext()).getPedidosAPI(requireContext(), email);
    }
}