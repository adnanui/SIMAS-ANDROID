package com.kelompok5.SIMAS.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.kelompok5.SIMAS.R;
import com.kelompok5.SIMAS.manager.FinancialManager;
import com.kelompok5.SIMAS.model.Transaction;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class WawasanFragment extends Fragment {

    private FinancialManager manager;
    private LocalDate selectedDate;
    private DateTimeFormatter monthFormatter;
    private String periodType = "Bulan";

    private TextView tvMonth, tvArusKas, tvVsBulanLalu, tvSaldoBersih, tvTotalPemasukan, tvTotalPengeluaran, tvChartTitle, tvPeriodType;
    private ImageButton btnPrev, btnNext;
    private BarChart barChart;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_wawasan, container, false);
        
        manager = FinancialManager.getInstance();
        selectedDate = LocalDate.now();
        monthFormatter = DateTimeFormatter.ofPattern("MMMM", new Locale("id", "ID"));

        initViews(view);
        setupEventListeners();
        updateUI();

        return view;
    }

    private void initViews(View v) {
        tvMonth = v.findViewById(R.id.tv_month);
        tvArusKas = v.findViewById(R.id.tv_arus_kas);
        tvVsBulanLalu = v.findViewById(R.id.tv_vs_bulan_lalu);
        tvSaldoBersih = v.findViewById(R.id.tv_saldo_bersih);
        tvTotalPemasukan = v.findViewById(R.id.tv_total_pemasukan);
        tvTotalPengeluaran = v.findViewById(R.id.tv_total_pengeluaran);
        tvChartTitle = v.findViewById(R.id.tv_chart_title);
        tvPeriodType = v.findViewById(R.id.tv_period_type);
        
        btnPrev = v.findViewById(R.id.btn_prev_month);
        btnNext = v.findViewById(R.id.btn_next_month);
        barChart = v.findViewById(R.id.bar_chart);

        barChart.setNoDataText("Tidak ada data");
        barChart.setNoDataTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary_dark));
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

        tvPeriodType.setOnClickListener(this::showPeriodPopup);
    }

    private void showPeriodPopup(View v) {
        PopupMenu popup = new PopupMenu(requireContext(), v);
        popup.getMenu().add("Minggu");
        popup.getMenu().add("Bulan");
        popup.getMenu().add("Tahun");
        popup.setOnMenuItemClickListener(item -> {
            periodType = item.getTitle().toString();
            tvPeriodType.setText(periodType + " ▾");
            updateUI();
            return true;
        });
        popup.show();
    }

    private void updateUI() {
        tvMonth.setText(selectedDate.format(monthFormatter));

        int year = selectedDate.getYear();
        int month = selectedDate.getMonthValue();

        List<Transaction> transactions = manager.getByMonth(year, month);
        
        double income = 0;
        double expense = 0;
        Map<String, Double> categoryMap = new HashMap<>();

        for (Transaction t : transactions) {
            if (t.getTipe().equals("PEMASUKAN")) {
                income += t.getNominal();
            } else {
                expense += t.getNominal();
                categoryMap.put(t.getKategori(), categoryMap.getOrDefault(t.getKategori(), 0.0) + t.getNominal());
            }
        }

        double netBalance = income - expense;
        double totalFlow = income + expense;

        tvTotalPemasukan.setText(formatCurrency(income));
        tvTotalPengeluaran.setText(formatCurrency(expense));
        tvSaldoBersih.setText(formatCurrency(netBalance));
        tvArusKas.setText(formatCurrency(totalFlow));

        calculateComparison(totalFlow, year, month);
        setupChart(categoryMap);
    }

    private void calculateComparison(double currentFlow, int year, int month) {
        LocalDate prevMonthDate = selectedDate.minusMonths(1);
        List<Transaction> prevTransactions = manager.getByMonth(prevMonthDate.getYear(), prevMonthDate.getMonthValue());
        double prevFlow = 0;
        for (Transaction t : prevTransactions) {
            prevFlow += t.getNominal();
        }

        if (prevFlow == 0) {
            tvVsBulanLalu.setText("+0% vs bulan lalu");
            tvVsBulanLalu.setTextColor(ContextCompat.getColor(requireContext(), R.color.income_green));
        } else {
            double percent = ((currentFlow - prevFlow) / prevFlow) * 100;
            String sign = percent >= 0 ? "+" : "";
            tvVsBulanLalu.setText(String.format(Locale.getDefault(), "%s%.1f%% vs bulan lalu", sign, percent));
            tvVsBulanLalu.setTextColor(percent >= 0 ? 
                    ContextCompat.getColor(requireContext(), R.color.income_green) : 
                    ContextCompat.getColor(requireContext(), R.color.expense_red));
        }
    }

    private void setupChart(Map<String, Double> dataMap) {
        if (dataMap.isEmpty()) {
            barChart.clear();
            return;
        }

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        int index = 0;

        for (Map.Entry<String, Double> entry : dataMap.entrySet()) {
            entries.add(new BarEntry(index, entry.getValue().floatValue()));
            labels.add(entry.getKey());
            index++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Pengeluaran");
        dataSet.setColor(ContextCompat.getColor(requireContext(), R.color.income_green)); // Using green as per screenshot for chart bars
        dataSet.setDrawValues(false);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f);

        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);
        xAxis.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary_dark));

        barChart.getAxisLeft().setEnabled(false);
        barChart.getAxisRight().setEnabled(false);
        
        barChart.animateY(800);
        barChart.invalidate();
    }

    private String formatCurrency(double amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        String formatted = formatter.format(amount).replace("Rp", "IDR ");
        return formatted.replace(",00", "");
    }
}