package com.kelompok5.SIMAS.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kelompok5.SIMAS.R;
import com.kelompok5.SIMAS.manager.FinancialManager;
import com.kelompok5.SIMAS.model.Transaction;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import android.widget.Toast;

public class HomeFragment extends Fragment {

    private FinancialManager manager;
    private LocalDate selectedDate;
    private DateTimeFormatter monthFormatter;
    private boolean isHidden = false;

    private TextView tvMonth, tvMainValue, tvMonthlySummary, tvNoTransactions;
    private ImageButton btnPrev, btnNext, btnHide;
    private RecyclerView rvTransactions;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        
        manager = FinancialManager.getInstance();
        selectedDate = LocalDate.now();
        monthFormatter = DateTimeFormatter.ofPattern("MMMM", new Locale("id", "ID"));

        initViews(view);
        setupEventListeners(view);
        updateUI();

        return view;
    }

    private void initViews(View v) {
        tvMonth = v.findViewById(R.id.tv_month_home);
        tvMainValue = v.findViewById(R.id.tv_main_value);
        tvMonthlySummary = v.findViewById(R.id.tv_total_monthly_summary);
        tvNoTransactions = v.findViewById(R.id.tv_no_transactions);
        
        btnPrev = v.findViewById(R.id.btn_prev_month_home);
        btnNext = v.findViewById(R.id.btn_next_month_home);
        btnHide = v.findViewById(R.id.btn_hide_value);
        
        rvTransactions = v.findViewById(R.id.rv_transactions_home);
        rvTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
    }

    private void setupEventListeners(View view) {
        btnPrev.setOnClickListener(v -> {
            selectedDate = selectedDate.minusMonths(1);
            updateUI();
        });

        btnNext.setOnClickListener(v -> {
            selectedDate = selectedDate.plusMonths(1);
            updateUI();
        });

        btnHide.setOnClickListener(v -> {
            isHidden = !isHidden;
            btnHide.setImageResource(isHidden ? android.R.drawable.ic_menu_close_clear_cancel : android.R.drawable.ic_menu_view);
            updateUI();
        });

        view.findViewById(R.id.tv_see_all).setOnClickListener(v ->
            androidx.navigation.Navigation.findNavController(v).navigate(R.id.transaksiFragment)
        );
    }

    private void updateUI() {
        tvMonth.setText(selectedDate.format(monthFormatter));

        int year = selectedDate.getYear();
        int month = selectedDate.getMonthValue();

        List<Transaction> transactions = manager.getByMonth(year, month);
        double monthlyExpense = 0;
        
        // Check for budget warnings
        boolean showWarning = false;
        Map<String, Double> limits = manager.getAllLimits();
        for (String category : limits.keySet()) {
            if (manager.isNearLimit(category) || manager.isOverLimit(category)) {
                showWarning = true;
                break;
            }
        }
        
        // Find warning view if it exists in a layout we can access
        // For now, I'll just check if there are transactions to display
        
        for (Transaction t : transactions) {
            if (t.getTipe().equals("PENGELUARAN")) {
                monthlyExpense += t.getNominal();
            }
        }

        if (isHidden) {
            tvMainValue.setText("••••••");
            tvMonthlySummary.setText("Total bulanan IDR ••••••");
        } else {
            tvMainValue.setText(formatValueOnly(monthlyExpense));
            tvMonthlySummary.setText("Total bulanan IDR " + formatValueOnly(monthlyExpense));
        }

        if (transactions.isEmpty()) {
            tvNoTransactions.setVisibility(View.VISIBLE);
            rvTransactions.setVisibility(View.GONE);
        } else {
            tvNoTransactions.setVisibility(View.GONE);
            rvTransactions.setVisibility(View.VISIBLE);
            
            com.kelompok5.SIMAS.adapter.TransactionAdapter adapter = new com.kelompok5.SIMAS.adapter.TransactionAdapter(transactions);
            rvTransactions.setAdapter(adapter);
        }
        
        if (showWarning) {
            Toast.makeText(requireContext(), "Peringatan: Ada anggaran yang hampir habis!", Toast.LENGTH_LONG).show();
        }
    }

    private String formatValueOnly(double amount) {
        NumberFormat formatter = NumberFormat.getInstance(new Locale("id", "ID"));
        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);
        return formatter.format(amount);
    }
}