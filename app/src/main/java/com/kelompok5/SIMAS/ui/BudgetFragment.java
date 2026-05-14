package com.kelompok5.SIMAS.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kelompok5.SIMAS.R;
import com.kelompok5.SIMAS.adapter.BudgetAdapter;
import com.kelompok5.SIMAS.manager.FinancialManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BudgetFragment extends Fragment {

    private TextView tvToggleBudget, tvToggleWallet;
    private LinearLayout layoutEmptyBudget;
    private RecyclerView rvBudgets, rvWallets;
    private ImageButton btnAddBudget;
    private FinancialManager manager;
    private boolean isBudgetSelected = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_budget, container, false);
        manager = FinancialManager.getInstance();
        
        initViews(view);
        setupEventListeners();
        updateUI();

        // Listen for category selection result
        getParentFragmentManager().setFragmentResultListener("requestKey", this, (requestKey, bundle) -> {
            String name = bundle.getString("category_name");
            String icon = bundle.getString("category_icon");
            showInputLimitDialog(name, icon);
        });
        
        return view;
    }

    private void initViews(View v) {
        tvToggleBudget = v.findViewById(R.id.tv_toggle_budget);
        tvToggleWallet = v.findViewById(R.id.tv_toggle_wallet);
        layoutEmptyBudget = v.findViewById(R.id.layout_empty_budget);
        rvBudgets = v.findViewById(R.id.rv_budgets);
        rvWallets = v.findViewById(R.id.rv_wallets);
        btnAddBudget = v.findViewById(R.id.btn_add_budget);

        rvBudgets.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvWallets.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(requireContext(), 2));
    }

    private void setupEventListeners() {
        tvToggleBudget.setOnClickListener(v -> selectToggle(true));
        tvToggleWallet.setOnClickListener(v -> selectToggle(false));
        btnAddBudget.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.pilihKategoriFragment));
        
        View btnFirst = layoutEmptyBudget.findViewById(R.id.btn_add_first_budget);
        if (btnFirst != null) {
            btnFirst.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.pilihKategoriFragment));
        }
    }

    private void selectToggle(boolean budget) {
        isBudgetSelected = budget;
        
        tvToggleBudget.setBackgroundResource(budget ? R.drawable.bg_toggle_selected : 0);
        tvToggleBudget.setTextColor(ContextCompat.getColor(requireContext(), 
                budget ? R.color.text_primary_dark : R.color.text_secondary_dark));
        
        tvToggleWallet.setBackgroundResource(!budget ? R.drawable.bg_toggle_selected : 0);
        tvToggleWallet.setTextColor(ContextCompat.getColor(requireContext(), 
                !budget ? R.color.text_primary_dark : R.color.text_secondary_dark));
        
        updateUI();
    }

    private void updateUI() {
        if (isBudgetSelected) {
            rvWallets.setVisibility(View.GONE);
            Map<String, Double> limits = manager.getAllLimits();
            Map<String, Double> totals = manager.getCategoryTotals();

            if (limits.isEmpty()) {
                layoutEmptyBudget.setVisibility(View.VISIBLE);
                rvBudgets.setVisibility(View.GONE);
            } else {
                layoutEmptyBudget.setVisibility(View.GONE);
                rvBudgets.setVisibility(View.VISIBLE);
                
                List<BudgetAdapter.BudgetModel> budgetModels = new ArrayList<>();
                for (Map.Entry<String, Double> entry : limits.entrySet()) {
                    budgetModels.add(new BudgetAdapter.BudgetModel(
                        entry.getKey(),
                        totals.getOrDefault(entry.getKey(), 0.0),
                        entry.getValue()
                    ));
                }
                rvBudgets.setAdapter(new BudgetAdapter(budgetModels));
            }
        } else {
            layoutEmptyBudget.setVisibility(View.GONE);
            rvBudgets.setVisibility(View.GONE);
            rvWallets.setVisibility(View.VISIBLE);
            
            List<com.kelompok5.SIMAS.model.Wallet> wallets = manager.getAllWallets();
            rvWallets.setAdapter(new com.kelompok5.SIMAS.adapter.WalletAdapter(wallets));
        }
    }

    private void showInputLimitDialog(String categoryName, String icon) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_budget, null);
        dialogView.findViewById(R.id.spinner_budget_category).setVisibility(View.GONE);
        
        TextView tvTitle = new TextView(requireContext());
        tvTitle.setText(icon + " " + categoryName);
        tvTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary_dark));
        tvTitle.setTextSize(18);
        tvTitle.setPadding(0, 0, 0, 16);
        ((LinearLayout)dialogView).addView(tvTitle, 0);

        EditText etLimit = dialogView.findViewById(R.id.et_budget_limit);

        new AlertDialog.Builder(requireContext(), R.style.Theme_SIMAS)
                .setTitle("Atur Batas")
                .setView(dialogView)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String limitStr = etLimit.getText().toString();
                    if (!limitStr.isEmpty()) {
                        manager.setBudgetLimit(categoryName, Double.parseDouble(limitStr));
                        updateUI();
                        Toast.makeText(requireContext(), "Anggaran " + categoryName + " disimpan", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}