package com.example.kti_pms.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kti_pms.DetailMarketUser;
import com.example.kti_pms.R;
import com.example.kti_pms.room.MarketEntity;

import java.util.List;

public class UserPenjualanAdapter extends RecyclerView.Adapter<UserPenjualanAdapter.ViewHolder> {

    private Context context;
    private List<MarketEntity> list;

    public UserPenjualanAdapter(Context context, List<MarketEntity> list) {
        this.context = context;
        this.list = list;
    }

    public void updateList(List<MarketEntity> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_penjualan_user, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        MarketEntity data = list.get(pos);

        h.tvNama.setText(data.getNama());
        h.tvJenis.setText(data.getJenis());
        h.tvKode.setText(data.getVolume());  // volume sebagai kode tanaman

        // Status
        if ("Disetujui".equalsIgnoreCase(data.getStatus())) {
            h.tvDisetujui.setVisibility(View.VISIBLE);
            h.tvStatus.setVisibility(View.GONE);
        } else {
            h.tvDisetujui.setVisibility(View.GONE);
            h.tvStatus.setVisibility(View.VISIBLE);
        }

        // ====== KLIK → DETAIL USER ======
        h.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailMarketUser.class);
            intent.putExtra("market_id", data.getId());
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNama, tvJenis, tvKode, tvDisetujui, tvStatus;

        public ViewHolder(@NonNull View v) {
            super(v);

            tvNama = v.findViewById(R.id.tvNama);
            tvJenis = v.findViewById(R.id.tvJenis);
            tvKode = v.findViewById(R.id.tvKodeTanaman);
            tvDisetujui = v.findViewById(R.id.tvDisetujui);
            tvStatus = v.findViewById(R.id.tvStatus);
        }
    }
}
