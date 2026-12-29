package com.example.app;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.app.adaptadores.ListaPedidosAdaptador;
import com.example.app.databinding.FragmentPedidosBinding;
import com.example.app.listeners.PedidosListener;
import com.example.app.modelo.Pedido;
import com.example.app.modelo.SingletonAnimais;

import java.util.ArrayList;

public class PedidosFragment extends Fragment implements PedidosListener {

    private FragmentPedidosBinding binding;
    private final ArrayList<Pedido> pedidos = new ArrayList<>();
    private ListaPedidosAdaptador adaptador;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPedidosBinding.inflate(inflater, container, false);

        binding.recyclerViewPedidos.setLayoutManager(new LinearLayoutManager(requireContext()));
        pedidos.clear();
        pedidos.addAll(SingletonAnimais.getInstance(requireContext()).getPedidos());
        adaptador = new ListaPedidosAdaptador(pedidos);
        binding.recyclerViewPedidos.setAdapter(adaptador);

        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        String email = requireContext().getSharedPreferences("app", Context.MODE_PRIVATE)
                .getString("EMAIL", "");
        SingletonAnimais.getInstance(requireContext()).getPedidosAPI(requireContext(), email, this);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onRefreshListaPedidos(ArrayList<Pedido> lista) {
        pedidos.clear();
        pedidos.addAll(lista);
        adaptador.notifyDataSetChanged();
    }
}