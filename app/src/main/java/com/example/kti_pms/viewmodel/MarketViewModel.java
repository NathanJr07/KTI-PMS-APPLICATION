package com.example.kti_pms.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.kti_pms.repository.MarketRepository;
import com.example.kti_pms.room.MarketEntity;

import java.util.List;

public class MarketViewModel extends AndroidViewModel {

    private final MarketRepository repository;

    private final LiveData<List<MarketEntity>> allMarkets;
    private final LiveData<List<MarketEntity>> pendingMarkets;
    private final LiveData<List<MarketEntity>> approvedMarkets;

    public MarketViewModel(@NonNull Application application) {
        super(application);
        repository = new MarketRepository(application);

        allMarkets = repository.getAllMarkets();
        pendingMarkets = repository.getPendingMarkets();
        approvedMarkets = repository.getApprovedMarkets();
    }

    // -----------------------------
    // GETTER LIST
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

    // -----------------------------
    // GET DETAIL
    // -----------------------------

    public LiveData<MarketEntity> getMarketById(String id) {
        return repository.getMarketById(id);
    }

    // -----------------------------
    // ACTION
    // -----------------------------

    public void insert(MarketEntity market) {
        repository.insert(market);
    }

    public void update(MarketEntity market) {
        repository.update(market);
    }

    public void delete(MarketEntity market) {
        repository.delete(market);
    }
}
