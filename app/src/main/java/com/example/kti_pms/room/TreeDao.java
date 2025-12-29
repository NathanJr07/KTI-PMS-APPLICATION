package com.example.kti_pms.room;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;
import androidx.room.OnConflictStrategy;

import java.util.List;

@Dao
public interface TreeDao {

    // Insert satu data
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(TreeEntity tree);

    // Update data
    @Update
    void update(TreeEntity tree);

    // Delete data
    @Delete
    void delete(TreeEntity tree);

    // Ambil semua data
    @Query("SELECT * FROM trees ORDER BY name ASC")
    LiveData<List<TreeEntity>> getAll();

    // Ambil satu data by ID (LiveData → otomatis update UI)
    @Query("SELECT * FROM trees WHERE id = :id LIMIT 1")
    LiveData<TreeEntity> getById(String id);

    // Search berdasarkan nama
    @Query("SELECT * FROM trees WHERE name LIKE '%' || :keyword || '%' ORDER BY name ASC")
    LiveData<List<TreeEntity>> search(String keyword);
}
