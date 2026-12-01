package com.example.dragonballapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView menu_inferior;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!new SessionManager(this).estaLogueado()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        menu_inferior = findViewById(R.id.menu_inferior);

        menu_inferior.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment fragment;
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    fragment = new HomeFragment();
                } else if (id == R.id.nav_solicitar) {
                    fragment = new SolicitarFragment();
                } else {
                    fragment = new ConfiguracionFragment();
                }
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.contenedor_fragments, fragment)
                        .commit();
                return true;
            }
        });

        if (savedInstanceState == null) {
            menu_inferior.setSelectedItemId(R.id.nav_home);
        }
    }
}
