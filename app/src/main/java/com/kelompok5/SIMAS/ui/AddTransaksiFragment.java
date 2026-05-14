package com.kelompok5.SIMAS.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.kelompok5.SIMAS.R;
import com.kelompok5.SIMAS.manager.FinancialManager;
import com.kelompok5.SIMAS.model.Transaction;
import com.kelompok5.SIMAS.model.Category;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class AddTransaksiFragment extends Fragment {

    private EditText etNominal, etTitle;
    private Spinner spinnerCategory;
    private TextView tvTypeExpense, tvTypeIncome, btnSave;
    private ImageButton btnBack;
    
    private String selectedType = "PENGELUARAN";
    private FinancialManager manager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_transaksi, container, false);
        manager = FinancialManager.getInstance();
        
        initViews(view);
        setupSpinner();
        setupEventListeners();
        
        return view;
    }

    private void initViews(View v) {
        etNominal = v.findViewById(R.id.et_nominal);
        etTitle = v.findViewById(R.id.et_title);
        spinnerCategory = v.findViewById(R.id.spinner_category);
        tvTypeExpense = v.findViewById(R.id.tv_type_expense);
        tvTypeIncome = v.findViewById(R.id.tv_type_income);
        btnSave = v.findViewById(R.id.btn_save);
        btnBack = v.findViewById(R.id.btn_back);
    }

    private void setupSpinner() {
        List<com.kelompok5.SIMAS.model.Category> categories = manager.getCategories();
        ArrayAdapter<com.kelompok5.SIMAS.model.Category> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupEventListeners() {
        tvTypeExpense.setOnClickListener(v -> selectType("PENGELUARAN"));
        tvTypeIncome.setOnClickListener(v -> selectType("PEMASUKAN"));
        
        btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
        
        btnSave.setOnClickListener(v -> saveTransaction());
    }

    private void selectType(String type) {
        selectedType = type;
        boolean isExpense = type.equals("PENGELUARAN");
        
        tvTypeExpense.setBackgroundResource(isExpense ? R.drawable.bg_toggle_selected : 0);
        tvTypeExpense.setTextColor(ContextCompat.getColor(requireContext(), 
                isExpense ? R.color.text_primary_dark : R.color.text_secondary_dark));
        
        tvTypeIncome.setBackgroundResource(!isExpense ? R.drawable.bg_toggle_selected : 0);
        tvTypeIncome.setTextColor(ContextCompat.getColor(requireContext(), 
                !isExpense ? R.color.text_primary_dark : R.color.text_secondary_dark));
    }

    private void saveTransaction() {
        String nominalStr = etNominal.getText().toString();
        String title = etTitle.getText().toString();
        String category = spinnerCategory.getSelectedItem().toString();
        
        if (nominalStr.isEmpty() || title.isEmpty()) {
            Toast.makeText(getContext(), "Harap isi semua bidang", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double nominal = Double.parseDouble(nominalStr);
            String id = UUID.randomUUID().toString();
            
            Transaction transaction = new Transaction(
                    id, title, nominal, category, selectedType, LocalDate.now(), ""
            );
            
            FinancialManager.getInstance().addTransaction(transaction);
            
            Toast.makeText(getContext(), "Transaksi berhasil disimpan!", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(requireView()).navigateUp();
            
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Nominal tidak valid", Toast.LENGTH_SHORT).show();
        }
    }
}