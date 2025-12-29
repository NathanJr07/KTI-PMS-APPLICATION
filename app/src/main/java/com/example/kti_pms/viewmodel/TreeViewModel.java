package com.example.kti_pms.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.kti_pms.repository.TreeRepository;
import com.example.kti_pms.room.TreeEntity;

import java.util.List;

public class TreeViewModel extends AndroidViewModel {

    private final TreeRepository repo;
    private final LiveData<List<TreeEntity>> allTrees;

    public TreeViewModel(@NonNull Application application) {
        super(application);
        repo = new TreeRepository(application);
        allTrees = repo.getAll();
    }

    // Ambil semua data (untuk listing)
    public LiveData<List<TreeEntity>> getAllTrees() {
        return allTrees;
    }

    // Ambil data berdasarkan ID (untuk SeeMore & Update)
    public LiveData<TreeEntity> getById(String id) {
        return repo.getById(id);
    }

    // Search data berdasarkan nama (opsional)
    public LiveData<List<TreeEntity>> search(String keyword) {
        return repo.search(keyword);
    }

    // Insert
    public void insert(TreeEntity t) {
        repo.insert(t);
    }

    // Update
    public void update(TreeEntity t) {
        repo.update(t);
    }

    // Delete
    public void delete(TreeEntity t) {
        repo.delete(t);
    }

    // Alias tambahan
    public void deleteTree(TreeEntity t) {
        delete(t);
    }
}
