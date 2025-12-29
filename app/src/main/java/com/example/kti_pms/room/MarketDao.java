package com.example.kti_pms.room;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MarketDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(MarketEntity market);

    @Update
    void update(MarketEntity market);

    @Delete
    void delete(MarketEntity market);

    // Semua data market
    @Query("SELECT * FROM market ORDER BY nama ASC")
    LiveData<List<MarketEntity>> getAllMarkets();

    // Detail berdasarkan ID
    @Query("SELECT * FROM market WHERE id = :id LIMIT 1")
    LiveData<MarketEntity> getMarketById(String id);

    // Data yang belum disetujui (status = 0)
    @Query("SELECT * FROM market WHERE status = 0 ORDER BY nama ASC")
    LiveData<List<MarketEntity>> getPendingMarkets();

    // Data yang sudah disetujui (status = 1)
    @Query("SELECT * FROM market WHERE status = 1 ORDER BY nama ASC")
    LiveData<List<MarketEntity>> getApprovedMarkets();
}
