package com.example.kti_pms.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kti_pms.R;
import com.example.kti_pms.room.TreeEntity;

import java.util.List;

public class TreeAdapter extends RecyclerView.Adapter<TreeAdapter.ViewHolder> {

    private final Context ctx;
    private List<TreeEntity> list;
    private final boolean isAdmin;

    // Callback untuk mengirim data ke Activity/Fragment
    public interface OnItemClick {
        void onSeeMore(TreeEntity model);
        void onUpdate(TreeEntity model);
        void onQR(TreeEntity model);
        void onDelete(TreeEntity model);
        void onSave(TreeEntity model);
    }

    private final OnItemClick callback;

    public TreeAdapter(Context ctx, List<TreeEntity> list, OnItemClick callback, boolean isAdmin) {
        this.ctx = ctx;
        this.list = list;
        this.callback = callback;
        this.isAdmin = isAdmin;
    }

    public void submitList(List<TreeEntity> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_tree_card, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        TreeEntity m = list.get(pos);

        h.tvTitle.setText(m.getName());
        h.tvCode.setText("Kode : " + m.getCode());
        h.tvDate.setText("Tanggal Tanam : " + m.getDate());
        h.tvDiameter.setText("Diameter Batang : " + m.getDiameter());
        h.tvLocation.setText("Lokasi : " + m.getLocation());
        h.tvPIC.setText("Penanggung Jawab : " + m.getPic());

        // tombol See More
        h.btnSeeMore.setOnClickListener(v -> callback.onSeeMore(m));

        if (isAdmin) {
            h.btnUpdate.setVisibility(View.VISIBLE);
            h.btnQR.setVisibility(View.VISIBLE);
            h.btnDelete.setVisibility(View.VISIBLE);

            h.btnUpdate.setOnClickListener(v -> callback.onUpdate(m));
            h.btnQR.setOnClickListener(v -> callback.onQR(m));
            h.btnDelete.setOnClickListener(v -> callback.onDelete(m));

        } else {
            h.btnUpdate.setVisibility(View.GONE);
            h.btnQR.setVisibility(View.GONE);
            h.btnDelete.setVisibility(View.GONE);

        }
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle, tvCode, tvDate, tvDiameter, tvLocation, tvPIC;
        Button btnSeeMore, btnUpdate, btnQR;
        ImageView btnDelete;

        public ViewHolder(@NonNull View v) {
            super(v);

            tvTitle = v.findViewById(R.id.tvTitle);
            tvCode = v.findViewById(R.id.tvCode);
            tvDate = v.findViewById(R.id.tvDate);
            tvDiameter = v.findViewById(R.id.tvDiameter);
            tvLocation = v.findViewById(R.id.tvLocation);
            tvPIC = v.findViewById(R.id.tvPIC);

            btnSeeMore = v.findViewById(R.id.btnSeeMore);
            btnUpdate = v.findViewById(R.id.btnUpdate);
            btnQR = v.findViewById(R.id.btnQR);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
