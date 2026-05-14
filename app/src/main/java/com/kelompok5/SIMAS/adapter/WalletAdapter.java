package com.kelompok5.SIMAS.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kelompok5.SIMAS.R;
import com.kelompok5.SIMAS.model.Wallet;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class WalletAdapter extends RecyclerView.Adapter<WalletAdapter.ViewHolder> {

    private List<Wallet> wallets;

    public WalletAdapter(List<Wallet> wallets) {
        this.wallets = wallets;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_wallet, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Wallet wallet = wallets.get(position);
        holder.tvIcon.setText(wallet.getIkon());
        holder.tvName.setText(wallet.getNama());
        
        NumberFormat formatter = NumberFormat.getInstance(new Locale("id", "ID"));
        holder.tvBalance.setText("IDR " + formatter.format(wallet.getSaldoAwal()));
    }

    @Override
    public int getItemCount() {
        return wallets.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvIcon, tvName, tvBalance;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIcon = itemView.findViewById(R.id.tv_wallet_icon);
            tvName = itemView.findViewById(R.id.tv_wallet_name);
            tvBalance = itemView.findViewById(R.id.tv_wallet_balance);
        }
    }
}