package com.kelompok5.SIMAS.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.kelompok5.SIMAS.R;
import com.kelompok5.SIMAS.adapter.CategorySelectAdapter;
import com.kelompok5.SIMAS.manager.FinancialManager;
import com.kelompok5.SIMAS.model.Category;

public class PilihKategoriFragment extends Fragment {

    private RecyclerView rvCategories;
    private MaterialButton btnLanjutkan, btnAddCustom;
    private ImageButton btnBack;
    private CategorySelectAdapter adapter;
    private FinancialManager manager;
    private Category selectedCategory;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pilih_kategori, container, false);
        manager = FinancialManager.getInstance();

        initViews(view);
        setupRecyclerView();
        setupEventListeners();

        return view;
    }

    private void initViews(View v) {
        rvCategories = v.findViewById(R.id.rv_category_list);
        btnLanjutkan = v.findViewById(R.id.btn_lanjutkan);
        btnAddCustom = v.findViewById(R.id.btn_add_custom_cat);
        btnBack = v.findViewById(R.id.btn_back_pilih);
    }

    private void setupRecyclerView() {
        rvCategories.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CategorySelectAdapter(manager.getCategories(), category -> {
            selectedCategory = category;
            btnLanjutkan.setEnabled(true);
            btnLanjutkan.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.text_primary_dark));
            btnLanjutkan.setTextColor(ContextCompat.getColor(requireContext(), R.color.bg_dark));
        });
        rvCategories.setAdapter(adapter);
    }

    private void setupEventListeners() {
        btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        btnAddCustom.setOnClickListener(v -> showAddCustomCategoryDialog());

        btnLanjutkan.setOnClickListener(v -> {
            if (selectedCategory != null) {
                Bundle result = new Bundle();
                result.putString("category_name", selectedCategory.getName());
                result.putString("category_icon", selectedCategory.getIcon());
                getParentFragmentManager().setFragmentResult("requestKey", result);
                Navigation.findNavController(v).navigateUp();
            }
        });
    }

    private void showAddCustomCategoryDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_custom_category, null);
        EditText etIcon = dialogView.findViewById(R.id.et_new_cat_icon);
        EditText etName = dialogView.findViewById(R.id.et_new_cat_name);

        new AlertDialog.Builder(requireContext(), R.style.Theme_SIMAS)
                .setView(dialogView)
                .setPositiveButton("Tambah", (dialog, which) -> {
                    String name = etName.getText().toString();
                    String icon = etIcon.getText().toString();
                    if (icon.isEmpty()) icon = "🏷️";
                    
                    if (!name.isEmpty()) {
                        Category newCat = new Category(name, icon);
                        manager.addCategory(newCat);
                        adapter.notifyItemInserted(0);
                        rvCategories.scrollToPosition(0);
                    } else {
                        Toast.makeText(requireContext(), "Nama kategori harus diisi", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}