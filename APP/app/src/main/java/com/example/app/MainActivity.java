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
            carregarFragmento(criarFragmento(item.getItemId()));
            binding.toolbar.setTitle(item.getTitle());
            return true;
        });
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        int id = binding.bottomNavigation.getSelectedItemId();
        binding.toolbar.setTitle(binding.bottomNavigation.getMenu().findItem(id).getTitle());
    }

    // chamado quando a MainActivity já existe e é aberta outra vez
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent.hasExtra(SEPARADOR)) {
            binding.bottomNavigation.setSelectedItemId(intent.getIntExtra(SEPARADOR, R.id.nav_main));
        }
    }

    private Fragment criarFragmento(int id) {
        if (id == R.id.nav_associacoes) return new AssociacoesFragment();
        if (id == R.id.nav_publicar) return new PublicarFragment();
        if (id == R.id.nav_meusPedidos) return new PedidosFragment();
        if (id == R.id.nav_prefile) return new PerfilFragment();
        return new ListaAnimaisFragment();
    }

    private void carregarFragmento(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}