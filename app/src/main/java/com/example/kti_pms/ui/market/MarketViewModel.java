package com.example.kti_pms.ui.market;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.kti_pms.model.MarketData;

import java.util.ArrayList;
import java.util.List;

public class MarketViewModel extends ViewModel {

    private final MutableLiveData<List<MarketData>> marketList = new MutableLiveData<>(new ArrayList<>());

    public LiveData<List<MarketData>> getMarketList() {
        return marketList;
    }

    public void addMarketData(MarketData data) {
        List<MarketData> currentList = marketList.getValue();
        currentList.add(data);
        marketList.setValue(currentList);
    }

    public void updateMarketData(int position, MarketData data) {
        List<MarketData> currentList = marketList.getValue();
        currentList.set(position, data);
        marketList.setValue(currentList);
    }
}
