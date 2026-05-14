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
import com.kelompok5.SIMAS.adapter.TransactionAdapter;
import com.kelompok5.SIMAS.manager.FinancialManager;
import com.kelompok5.SIMAS.model.Transaction;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class TransaksiFragment extends Fragment {

    private FinancialManager manager;
    private LocalDate selectedDate;
    private DateTimeFormatter monthFormatter;

    private TextView tvMonth;
    private ImageButton btnPrev, btnNext;
    private RecyclerView rvTransactions;
    private TransactionAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transaksi, container, false);
        
        manager = FinancialManager.getInstance();
        selectedDate = LocalDate.now();
        monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("id", "ID"));

        initViews(view);
        setupEventListeners();
        updateUI();

        return view;
    }

    private void initViews(View v) {
        tvMonth = v.findViewById(R.id.tv_month_list);
        btnPrev = v.findViewById(R.id.btn_prev_month_list);
        btnNext = v.findViewById(R.id.btn_next_month_list);
        rvTransactions = v.findViewById(R.id.rv_all_transactions);
        
        rvTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
    }

    private void setupEventListeners() {
        btnPrev.setOnClickListener(v -> {
            selectedDate = selectedDate.minusMonths(1);
            updateUI();
        });

        btnNext.setOnClickListener(v -> {
            selectedDate = selectedDate.plusMonths(1);
            updateUI();
        });
    }

    private void updateUI() {
        tvMonth.setText(selectedDate.format(monthFormatter));
        
        List<Transaction> transactions = manager.getByMonth(selectedDate.getYear(), selectedDate.getMonthValue());
        
        if (adapter == null) {
            adapter = new TransactionAdapter(transactions);
            rvTransactions.setAdapter(adapter);
        } else {
            adapter.setTransactions(transactions);
        }
    }
}