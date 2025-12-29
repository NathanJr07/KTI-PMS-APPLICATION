package com.example.kti_pms.Admin.market;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.kti_pms.R;
import com.example.kti_pms.adapter.MarketAdminAdapter;
import com.example.kti_pms.room.MarketEntity;
import com.example.kti_pms.viewmodel.MarketViewModel;

import java.util.ArrayList;
import java.util.List;

public class MarketAdminFragment extends Fragment {

    private RecyclerView rvMarket;
    private TextView tvNoData;
    private RadioGroup rgStatus;
    private RadioButton rbSemua, rbBelum, rbDisetujui;
    private EditText inputSearch;

    private MarketAdminAdapter adapter;
    private MarketViewModel viewModel;

    // allData = sumber data (LiveData dari ViewModel)
    private List<MarketEntity> allData = new ArrayList<>();
    // filteredList = data yang ditampilkan di adapter
    private List<MarketEntity> filteredList = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_market_admin, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvMarket = view.findViewById(R.id.rvMarketAdmin);
        tvNoData = view.findViewById(R.id.tvNoData);

        rgStatus = view.findViewById(R.id.rgStatus);
        rbSemua = view.findViewById(R.id.rbSemua);
        rbBelum = view.findViewById(R.id.rbBelum);
        rbDisetujui = view.findViewById(R.id.rbDisetujui);

        inputSearch = view.findViewById(R.id.inputSearch);

        rvMarket.setLayoutManager(new LinearLayoutManager(requireContext()));

        viewModel = new ViewModelProvider(requireActivity()).get(MarketViewModel.class);

        adapter = new MarketAdminAdapter(requireContext(), filteredList, new MarketAdminAdapter.OnMarketClick() {
            @Override
            public void onItemClick(MarketEntity data) {
                Intent intent = new Intent(getContext(), com.example.kti_pms.DetailMarketAdmin.class);
                intent.putExtra("market_id", data.getId());
                startActivity(intent);
            }

            @Override
            public void onApproveClick(MarketEntity data) {
                // user clicked on "Belum Disetujui" badge -> set to disetujui
                data.setStatus("disetujui");
                viewModel.update(data);
            }

            @Override
            public void onSetBelumClick(MarketEntity data) {
                // user clicked on "Disetujui" badge -> set back to belum
                data.setStatus("belum");
                viewModel.update(data);
            }

            @Override
            public void onDeleteClick(MarketEntity data) {
                showDeleteDialog(data);
            }
        });

        rvMarket.setAdapter(adapter);

        // Setup: single observer + filters
        setupObserver();
        setupFiltersAndSearch();
    }

    private void setupObserver() {
        // observe once (no multiple observers)
        viewModel.getAllMarkets().observe(getViewLifecycleOwner(), markets -> {
            if (markets == null) {
                allData = new ArrayList<>();
            } else {
                allData = new ArrayList<>(markets);
            }
            applyFiltersAndSearch();
        });
    }

    private void setupFiltersAndSearch() {
        // Radio buttons
        rgStatus.setOnCheckedChangeListener((group, checkedId) -> applyFiltersAndSearch());

        // Search text watcher
        inputSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFiltersAndSearch();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void applyFiltersAndSearch() {
        String q = inputSearch.getText() != null ? inputSearch.getText().toString().trim().toLowerCase() : "";
        List<MarketEntity> result = new ArrayList<>();

        for (MarketEntity m : allData) {
            // treat null/empty status as "belum" (so newly created items without status fall into "Semua" and "Belum")
            String status = m.getStatus() == null ? "belum" : m.getStatus().toLowerCase();

            boolean statusMatch;
            if (rbSemua.isChecked()) {
                // Semua = show everything
                statusMatch = true;
            } else if (rbDisetujui.isChecked()) {
                statusMatch = status.equals("disetujui");
            } else { // rbBelum
                // Belum = anything that is not disetujui
                statusMatch = !status.equals("disetujui");
            }

            boolean searchMatch = q.isEmpty() ||
                    (m.getNama() != null && m.getNama().toLowerCase().contains(q)) ||
                    (m.getJenis() != null && m.getJenis().toLowerCase().contains(q)) ||
                    (m.getVolume() != null && m.getVolume().toLowerCase().contains(q));

            if (statusMatch && searchMatch) result.add(m);
        }

        updateList(result);
    }

    private void updateList(List<MarketEntity> markets) {
        filteredList.clear();
        if (markets != null) filteredList.addAll(markets);
        adapter.notifyDataSetChanged();

        if (filteredList.isEmpty()) {
            tvNoData.setVisibility(View.VISIBLE);
            rvMarket.setVisibility(View.GONE);
        } else {
            tvNoData.setVisibility(View.GONE);
            rvMarket.setVisibility(View.VISIBLE);
        }
    }

    private void showDeleteDialog(MarketEntity model) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Hapus Data?")
                .setMessage("Yakin ingin menghapus \"" + model.getNama() + "\" ?")
                .setPositiveButton("Hapus", (d, w) -> {
                    viewModel.delete(model);
                    Toast.makeText(requireContext(), "Data terhapus", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
