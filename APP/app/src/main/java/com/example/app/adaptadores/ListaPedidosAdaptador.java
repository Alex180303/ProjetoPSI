package com.example.app.adaptadores;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.app.R;
import com.example.app.modelo.Pedido;

import java.util.ArrayList;

// Cria um cartão por cada pedido de adoção (item_pedido.xml) e preenche-o
public class ListaPedidosAdaptador extends RecyclerView.Adapter<ListaPedidosAdaptador.ViewHolder> {

    private ArrayList<Pedido> pedidos;

    public ListaPedidosAdaptador(ArrayList<Pedido> pedidos) {
        this.pedidos = pedidos;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pedido, parent, false);
        return new ViewHolder(view);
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
        private TextView txtAnimal, txtData, txtEstado;

        public ViewHolder(View itemView) {
            super(itemView);
            txtAnimal = itemView.findViewById(R.id.txt_animal);
            txtData = itemView.findViewById(R.id.txt_data);
            txtEstado = itemView.findViewById(R.id.txt_estado);
        }

        public void update(Pedido pedido) {
            txtAnimal.setText(pedido.getAnimal());
            txtData.setText(pedido.getData());
            txtEstado.setText(pedido.getEstado());
        }
    }
}