package com.example.kti_pms.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.kti_pms.room.AppDatabase;
import com.example.kti_pms.room.TreeDao;
import com.example.kti_pms.room.TreeEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TreeRepository {

    private final TreeDao dao;
    private final LiveData<List<TreeEntity>> allTrees;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public TreeRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        dao = db.treeDao();
        allTrees = dao.getAll();
    }

    // Ambil semua data
    public LiveData<List<TreeEntity>> getAll() {
        return allTrees;
    }

    // Ambil data berdasarkan ID
    public LiveData<TreeEntity> getById(String id) {
        return dao.getById(id);
    }

    // Search berdasarkan nama
    public LiveData<List<TreeEntity>> search(String keyword) {
        return dao.search(keyword);
    }

    // Insert data
    public void insert(TreeEntity tree) {
        executor.execute(() -> dao.insert(tree));
    }

    // Update data
    public void update(TreeEntity tree) {
        executor.execute(() -> dao.update(tree));
    }

    // Delete data
    public void delete(TreeEntity tree) {
        executor.execute(() -> dao.delete(tree));
    }
}
