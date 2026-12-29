package com.example.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.app.databinding.FragmentPublicarBinding;

public class PublicarFragment extends Fragment {

    private FragmentPublicarBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPublicarBinding.inflate(inflater, container, false);

        binding.btnPublicar.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Anúncio publicado", Toast.LENGTH_SHORT).show());

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}