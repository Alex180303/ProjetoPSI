package com.example.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.app.adaptadores.ListaAnimaisAdaptador;
import com.example.app.databinding.FragmentListaAnimaisBinding;
import com.example.app.listeners.AnimaisListener;
import com.example.app.modelo.Animal;
import com.example.app.modelo.SingletonAnimais;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;

public class ListaAnimaisFragment extends Fragment
        implements AnimaisListener, ListaAnimaisAdaptador.OnAnimalClickListener {

    private FragmentListaAnimaisBinding binding;
    private ListaAnimaisAdaptador adaptador;
    private final ArrayList<Animal> animais = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentListaAnimaisBinding.inflate(inflater, container, false);
        binding.recyclerViewAnimais.setLayoutManager(new LinearLayoutManager(requireContext()));
        animais.clear();
        animais.addAll(SingletonAnimais.getInstance(requireContext()).getAnimais());
        adaptador = new ListaAnimaisAdaptador(animais, this);
        binding.recyclerViewAnimais.setAdapter(adaptador);

        carregarFiltros();
        carregarAnimais();
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onAnimalClick(Animal animal) {
        Intent intent = new Intent(requireContext(), AnuncioActivity.class);
        intent.putExtra(AnuncioActivity.ID, animal.getId());
        startActivity(intent);
    }

    private void carregarAnimais() {
        if (binding == null) return;
        SingletonAnimais.getInstance(requireContext()).getAnimaisAPI(requireContext(),
                "especie=" + valor(binding.especieSpinner)
                        + "&porte=" + valor(binding.porteSpinner)
                        + "&idade=" + valor(binding.idadeSpinner)
                        + "&sexo=" + valor(binding.sexoSpinner)
                        + "&localidade=" + valor(binding.localidadeSpinner),
                this);
    }

    @Override
    public void onRefreshListaAnimais(ArrayList<Animal> lista) {
        animais.clear();
        animais.addAll(lista);
        adaptador.notifyDataSetChanged();
    }

    private String valor(Spinner spinner) {
        if (spinner.getSelectedItemPosition() <= 0) return "";
        return Uri.encode(spinner.getSelectedItem().toString());
    }

    private void carregarFiltros() {
        SingletonAnimais.getInstance(requireContext()).getDadosAPI(requireContext(), "filtros.php", dados -> {
            if (binding == null) return; // o utilizador já mudou de ecrã
            try {
                preencher(binding.especieSpinner, "Espécie", dados.getJSONArray("especies"));
                preencher(binding.porteSpinner, "Porte", dados.getJSONArray("portes"));
                preencher(binding.idadeSpinner, "Idade", dados.getJSONArray("idades"));
                preencher(binding.sexoSpinner, "Sexo", dados.getJSONArray("sexos"));
                preencher(binding.localidadeSpinner, "Local", dados.getJSONArray("localidades"));
            } catch (JSONException e) {
                Toast.makeText(requireContext(), "Resposta inválida do servidor", Toast.LENGTH_LONG).show();
            }
        });
    }

    // a primeira opção é o título (serve de "sem filtro")
    private void preencher(Spinner spinner, String titulo, JSONArray opcoes) throws JSONException {
        ArrayList<String> lista = new ArrayList<>();
        lista.add(titulo);
        for (int i = 0; i < opcoes.length(); i++) {
            lista.add(opcoes.getString(i));
        }
        spinner.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, lista));

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                carregarAnimais();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }
}