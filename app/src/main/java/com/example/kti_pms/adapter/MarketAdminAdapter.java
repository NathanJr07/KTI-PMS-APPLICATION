package com.example.kti_pms.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.kti_pms.R;
import com.example.kti_pms.room.MarketEntity;

import java.util.List;

public class MarketAdminAdapter extends RecyclerView.Adapter<MarketAdminAdapter.ViewHolder> {

    private Context context;
    private List<MarketEntity> list;
    private OnMarketClick listener;

    public interface OnMarketClick {
        void onItemClick(MarketEntity data);
        void onApproveClick(MarketEntity data);   // when click "Belum Disetujui" -> set approved
        void onSetBelumClick(MarketEntity data);  // when click "Disetujui" -> set back to belum
        void onDeleteClick(MarketEntity data);
    }

    public MarketAdminAdapter(Context context, List<MarketEntity> list, OnMarketClick listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    public void updateList(List<MarketEntity> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MarketAdminAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_market_card, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MarketAdminAdapter.ViewHolder h, int pos) {
        MarketEntity data = list.get(pos);

        h.tvNama.setText(data.getNama() != null ? data.getNama() : "-");
        h.tvJenis.setText(data.getJenis() != null ? data.getJenis() : "-");
        h.tvKode.setText(data.getVolume() != null ? data.getVolume() : "-");

        // load image safe (if you store Uri or url)
        String path = data.getImagePath();
        if (path == null || path.isEmpty() || path.equals("default_tree")) {
            h.imgTree.setImageResource(R.drawable.default_tree);
        } else {
            Glide.with(context)
                    .load(Uri.parse(path))
                    .error(R.drawable.default_tree)
                    .into(h.imgTree);
        }

        // status handling: show either green badge (tvDisetujui) or red badge (tvStatus)
        String status = data.getStatus() == null ? "belum" : data.getStatus().toLowerCase();

        if ("disetujui".equalsIgnoreCase(status)) {
            h.tvDisetujui.setVisibility(View.VISIBLE);
            h.tvStatus.setVisibility(View.GONE);
        } else {
            h.tvDisetujui.setVisibility(View.GONE);
            h.tvStatus.setVisibility(View.VISIBLE);
        }

        // card click -> detail
        h.card.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(data);
        });

        // click red badge => approve
        h.tvStatus.setOnClickListener(v -> {
            if (listener != null) listener.onApproveClick(data);
        });

        // click green badge => set back to belum
        h.tvDisetujui.setOnClickListener(v -> {
            if (listener != null) listener.onSetBelumClick(data);
        });

        // delete
        h.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(data);
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNama, tvJenis, tvKode, tvDisetujui, tvStatus;
        ImageView imgTree, btnDelete;
        CardView card;

        public ViewHolder(@NonNull View v) {
            super(v);
            card = (CardView) v;
            tvNama = v.findViewById(R.id.tvNama);
            tvJenis = v.findViewById(R.id.tvJenis);
            tvKode = v.findViewById(R.id.tvKodeTanaman);
            tvDisetujui = v.findViewById(R.id.tvDisetujui);
            tvStatus = v.findViewById(R.id.tvStatus);
            imgTree = v.findViewById(R.id.imgTree);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
