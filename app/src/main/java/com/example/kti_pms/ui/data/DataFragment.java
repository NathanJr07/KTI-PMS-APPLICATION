package com.example.kti_pms.ui.data;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.kti_pms.SeeMore;
import com.example.kti_pms.adapter.TreeAdapter;
import com.example.kti_pms.databinding.FragmentDataBinding;
import com.example.kti_pms.room.TreeEntity;
import com.example.kti_pms.viewmodel.TreeViewModel;

import java.util.ArrayList;
import java.util.List;

public class DataFragment extends Fragment {

    private FragmentDataBinding binding;
    private TreeAdapter adapter;
    private List<TreeEntity> treeList = new ArrayList<>();
    private TreeViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDataBinding.inflate(inflater, container, false);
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

            @Override public void onUpdate(TreeEntity model) { }
            @Override public void onQR(TreeEntity model) { }
            @Override public void onDelete(TreeEntity model) { }

            @Override
            public void onSave(TreeEntity model) {
                Toast.makeText(requireContext(), "Saved: " + model.getName(), Toast.LENGTH_SHORT).show();
            }
        };

        binding.recyclerTrees.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TreeAdapter(requireContext(), treeList, clickListener, false);
        binding.recyclerTrees.setAdapter(adapter);

        viewModel.getAllTrees().observe(getViewLifecycleOwner(), trees -> {
            treeList = trees != null ? trees : new ArrayList<>();
            adapter.submitList(treeList);
        });

        binding.inputSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) { }
        });
    }

    private void filter(String query) {
        if (query == null) query = "";
        String lower = query.toLowerCase();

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
