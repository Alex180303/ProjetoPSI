package com.example.app;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.app.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    public static final String SEPARADOR = "com.example.app.SEPARADOR";
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (savedInstanceState == null) {
            int separador = getIntent().getIntExtra(SEPARADOR, R.id.nav_main);
            binding.bottomNavigation.setSelectedItemId(separador);
            carregarFragmento(criarFragmento(separador));
        }

        binding.bottomNavigation.setOnItemReselectedListener(item -> { });
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment fragmento = criarFragmento(id);
            if (fragmento != null) {
                carregarFragmento(fragmento);
                binding.toolbar.setTitle(item.getTitle());
            } else {
                // Publicar e Perfil ainda são Activities
                Class<?> destino = id == R.id.nav_publicar ? PublicarActivity.class : PerfilActivity.class;
                startActivity(new Intent(this, destino));
                finish();
            }
            return true;
        });
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        int id = binding.bottomNavigation.getSelectedItemId();
        binding.toolbar.setTitle(binding.bottomNavigation.getMenu().findItem(id).getTitle());
    }

    private Fragment criarFragmento(int id) {
        if (id == R.id.nav_main) return new ListaAnimaisFragment();
        if (id == R.id.nav_associacoes) return new AssociacoesFragment();
        if (id == R.id.nav_meusPedidos) return new PedidosFragment();
        return null;
    }

    private void carregarFragmento(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}