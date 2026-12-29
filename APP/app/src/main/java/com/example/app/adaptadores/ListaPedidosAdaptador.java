package com.example.app.adaptadores;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.example.app.databinding.ItemPedidoBinding;
import com.example.app.modelo.Pedido;

import java.util.ArrayList;

// Cria um cartão por cada pedido de adoção (item_pedido.xml) e preenche-o
public class ListaPedidosAdaptador extends RecyclerView.Adapter<ListaPedidosAdaptador.ViewHolder> {

    private final ArrayList<Pedido> pedidos;

    public ListaPedidosAdaptador(ArrayList<Pedido> pedidos) {
        this.pedidos = pedidos;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        ItemPedidoBinding binding = ItemPedidoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        holder.update(pedidos.get(position));
    }

    @Override
    public int getItemCount() {
        return pedidos.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        private final ItemPedidoBinding binding;

        public ViewHolder(ItemPedidoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void update(Pedido pedido) {
            binding.txtAnimal.setText(pedido.getAnimal());
            binding.txtData.setText(pedido.getData());
            binding.txtEstado.setText(pedido.getEstado());
        }
    }
}