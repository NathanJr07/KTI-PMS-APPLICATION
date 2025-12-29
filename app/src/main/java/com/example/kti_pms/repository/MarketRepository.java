package com.example.kti_pms.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.kti_pms.room.AppDatabase;
import com.example.kti_pms.room.MarketDao;
import com.example.kti_pms.room.MarketEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MarketRepository {

    private final MarketDao marketDao;

    private final LiveData<List<MarketEntity>> allMarkets;
    private final LiveData<List<MarketEntity>> pendingMarkets;
    private final LiveData<List<MarketEntity>> approvedMarkets;

    private final ExecutorService executorService;

    public MarketRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        marketDao = db.marketDao();

        // Ambil semua data
        allMarkets = marketDao.getAllMarkets();

        // Ambil data yang belum disetujui
        pendingMarkets = marketDao.getPendingMarkets();

        // Ambil data yang sudah disetujui
        approvedMarkets = marketDao.getApprovedMarkets();

        executorService = Executors.newSingleThreadExecutor();
    }

    // -----------------------------
    // GETTER DATA
    // -----------------------------

    public LiveData<List<MarketEntity>> getAllMarkets() {
        return allMarkets;
    }

    public LiveData<List<MarketEntity>> getPendingMarkets() {
        return pendingMarkets;
    }

    public LiveData<List<MarketEntity>> getApprovedMarkets() {
        return approvedMarkets;
    }

    public LiveData<MarketEntity> getMarketById(String id) {
        return marketDao.getMarketById(id);
    }

    // -----------------------------
    // ACTION
    // -----------------------------

    public void insert(final MarketEntity market) {
        executorService.execute(() -> marketDao.insert(market));
    }

    public void update(final MarketEntity market) {
        executorService.execute(() -> marketDao.update(market));
    }

    public void delete(final MarketEntity market) {
        executorService.execute(() -> marketDao.delete(market));
    }
}