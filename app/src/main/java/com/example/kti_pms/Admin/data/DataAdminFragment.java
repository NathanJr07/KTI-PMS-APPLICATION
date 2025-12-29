package com.example.kti_pms.Admin.data;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.kti_pms.R;
import com.example.kti_pms.SeeMore;
import com.example.kti_pms.activity_qr_display;
import com.example.kti_pms.adapter.TreeAdapter;
import com.example.kti_pms.databinding.FragmentDataAdminBinding;
import com.example.kti_pms.fragment_create_tree;
import com.example.kti_pms.fragment_update_tree;
import com.example.kti_pms.room.TreeEntity;
import com.example.kti_pms.viewmodel.TreeViewModel;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class DataAdminFragment extends Fragment {

    private FragmentDataAdminBinding binding;
    private TreeAdapter adapter;
    private List<TreeEntity> treeList = new ArrayList<>();
    private TreeViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDataAdminBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(TreeViewModel.class);

        TreeAdapter.OnItemClick clickListener = new TreeAdapter.OnItemClick() {

            @Override
            public void onSeeMore(TreeEntity model) {
                Intent i = new Intent(requireContext(), SeeMore.class);
                i.putExtra("TREE_ID", model.getId());
                startActivity(i);
            }

            @Override
            public void onUpdate(TreeEntity model) {
                Bundle b = new Bundle();
                b.putString("TREE_ID", model.getId());

                fragment_update_tree fragment = new fragment_update_tree();
                fragment.setArguments(b);

                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .addToBackStack(null)
                        .commit();
            }

            @Override
            public void onQR(TreeEntity model) {
                // -------------------------------
                // FIX UTAMA QR (HANYA BAGIAN INI)
                // -------------------------------
                Intent i = new Intent(requireContext(), activity_qr_display.class);

                // Pastikan QR berisi data yang valid dan bisa di-scan
                String qrData = "kti://tree?id=" + model.getId();

                i.putExtra("QR_CONTENT", qrData);
                startActivity(i);
            }

            @Override
            public void onDelete(TreeEntity model) {
                showDeleteDialog(model);
            }

            @Override
            public void onSave(TreeEntity model) {}
        };

        binding.recyclerTrees.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TreeAdapter(requireContext(), treeList, clickListener, true);
        binding.recyclerTrees.setAdapter(adapter);

        viewModel.getAllTrees().observe(getViewLifecycleOwner(), trees -> {
            treeList = trees != null ? trees : new ArrayList<>();
            adapter.submitList(treeList);
        });

        binding.btnCreateNew.setOnClickListener(v -> openCreateTreeFragment());

        binding.inputSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void showDeleteDialog(TreeEntity model) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Data?")
                .setMessage("Hapus data \"" + model.getName() + "\"?")
                .setPositiveButton("Delete", (d, w) -> deleteTree(model))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteTree(TreeEntity model) {
        if (model.getImagePath() != null) {
            File f = new File(model.getImagePath());
            if (f.exists()) f.delete();
        }

        viewModel.deleteTree(model);
        Toast.makeText(requireContext(), "Deleted: " + model.getName(), Toast.LENGTH_SHORT).show();
    }

    private void openCreateTreeFragment() {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new fragment_create_tree())
                .addToBackStack(null)
                .commit();
    }

    private void filter(String q) {
        if (q == null) q = "";
        String lower = q.toLowerCase();

        List<TreeEntity> filtered = new ArrayList<>();
        for (TreeEntity t : treeList) {
            if (t.getName().toLowerCase().contains(lower) ||
                    t.getCode().toLowerCase().contains(lower) ||
                    t.getLocation().toLowerCase().contains(lower)) {
                filtered.add(t);
            }
        }
        adapter.submitList(filtered);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
