package com.kelompok5.SIMAS;

import android.os.Bundle;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        navController = navHostFragment.getNavController();

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        NavigationUI.setupWithNavController(bottomNav, navController);

        FloatingActionButton fabAdd = findViewById(R.id.fab_add);
        fabAdd.setOnClickListener(this::showAddMenu);
    }

    private void showAddMenu(View view) {
        PopupMenu popupMenu = new PopupMenu(this, view);
        popupMenu.getMenu().add("Manual");
        popupMenu.getMenu().add("Unggah");
        popupMenu.getMenu().add("Input Teks");
        popupMenu.getMenu().add("Bagi Tagihan");
        
        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getTitle().equals("Manual")) {
                navController.navigate(R.id.addTransaksiFragment);
            } else {
                Toast.makeText(this, "Fitur " + item.getTitle() + " akan segera hadir", Toast.LENGTH_SHORT).show();
            }
            return true;
        });
        popupMenu.show();
    }
}