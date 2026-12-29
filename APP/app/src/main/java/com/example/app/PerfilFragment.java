package com.example.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.app.databinding.FragmentPerfilBinding;
import com.example.app.modelo.SingletonAnimais;

public class PerfilFragment extends Fragment {

    private FragmentPerfilBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPerfilBinding.inflate(inflater, container, false);

        carregarDados();

        binding.btnGuardar.setOnClickListener(v -> guardar());
        binding.btnAlterarPassword.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Em breve", Toast.LENGTH_SHORT).show());
        binding.itemFavoritos.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), FavoritosActivity.class)));
        binding.itemDescontos.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), DescontosActivity.class)));
        binding.itemNotificacoes.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), NotificacaoActivity.class)));
        binding.btnTerminarSessao.setOnClickListener(v -> terminarSessao());

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private SharedPreferences sessao() {
        return requireContext().getSharedPreferences("app", Context.MODE_PRIVATE);
    }

    private void carregarDados() {
        String email = sessao().getString("EMAIL", "");
        String nome = sessao().getString("NOME", "");

        if (binding.tilEmail.getEditText() != null) {
            binding.tilEmail.getEditText().setText(email);
        }
        if (binding.tilNome.getEditText() != null) {
            binding.tilNome.getEditText().setText(nome);
        }
        if (!nome.isEmpty()) {
            binding.txtNomePerfil.setText(nome);
        }

        // Estado guardado da biometria
        SharedPreferences definicoes = requireContext()
                .getSharedPreferences("definicoes", Context.MODE_PRIVATE);
        binding.switchBiometria.setChecked(definicoes.getBoolean("biometria", false));
        binding.switchBiometria.setOnCheckedChangeListener((buttonView, isChecked) ->
                definicoes.edit().putBoolean("biometria", isChecked).apply());
    }

    private void guardar() {
        binding.tilNome.setError(null);

        String nome = lerTexto(binding.tilNome.getEditText());
        if (nome.isEmpty()) {
            binding.tilNome.setError("Nome obrigatório");
            return;
        }
        SharedPreferences prefs = sessao();
        String email = prefs.getString("EMAIL", "");

        SingletonAnimais.getInstance(requireContext()).guardarNomeAPI(requireContext(), email, nome, () -> {
            Sessao.nome = nome;
            prefs.edit().putString("NOME", nome).apply();
            if (binding != null) { // o utilizador pode já ter mudado de separador
                binding.txtNomePerfil.setText(nome);
            }
        });
    }

    private void terminarSessao() {
        SingletonAnimais.getInstance(requireContext()).limparPedidos();
        sessao().edit().remove("EMAIL").remove("NOME").remove("TOKEN").apply();
        Sessao.nome = "";

        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private String lerTexto(EditText campo) {
        return campo == null ? "" : campo.getText().toString().trim();
    }
}