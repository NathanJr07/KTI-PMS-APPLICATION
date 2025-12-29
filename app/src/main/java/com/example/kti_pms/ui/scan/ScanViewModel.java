package com.example.kti_pms.ui.scan;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class ScanViewModel extends ViewModel {

    private final MutableLiveData<String> text = new MutableLiveData<>();

    public ScanViewModel() {
        text.setValue("This is Scan Fragment");
    }

    public LiveData<String> getText() {
        return text;
    }
}
