package com.kelompok5.SIMAS.adapter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.kelompok5.SIMAS.R;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.ViewHolder> {

    private List<BudgetModel> budgetList;

    public BudgetAdapter(List<BudgetModel> budgetList) {
        this.budgetList = budgetList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_budget, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BudgetModel item = budgetList.get(position);
        holder.tvCategory.setText(item.category);
        
        int percent = (int) ((item.spent / item.limit) * 100);
        holder.tvPercent.setText(percent + "%");
        holder.pbBudget.setProgress(Math.min(percent, 100));

        // Color logic based on percentage (as per plan)
        int color;
        if (percent >= 90) {
            color = ContextCompat.getColor(holder.itemView.getContext(), R.color.expense_red);
        } else if (percent >= 80) {
            color = Color.YELLOW; // or a yellow from colors.xml
        } else {
            color = ContextCompat.getColor(holder.itemView.getContext(), R.color.income_green);
        }
        
        holder.pbBudget.setProgressTintList(ColorStateList.valueOf(color));
        holder.tvPercent.setTextColor(color);

        NumberFormat formatter = NumberFormat.getInstance(new Locale("id", "ID"));
        holder.tvSpent.setText("IDR " + formatter.format(item.spent) + " terpakai");
        holder.tvLimit.setText("dari IDR " + formatter.format(item.limit));
    }

    @Override
    public int getItemCount() {
        return budgetList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvPercent, tvSpent, tvLimit;
        ProgressBar pbBudget;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tv_budget_category);
            tvPercent = itemView.findViewById(R.id.tv_budget_percent);
            tvSpent = itemView.findViewById(R.id.tv_budget_spent);
            tvLimit = itemView.findViewById(R.id.tv_budget_limit);
            pbBudget = itemView.findViewById(R.id.pb_budget);
        }
    }

    public static class BudgetModel {
        String category;
        double spent;
        double limit;

        public BudgetModel(String category, double spent, double limit) {
            this.category = category;
            this.spent = spent;
            this.limit = limit;
        }
    }
}