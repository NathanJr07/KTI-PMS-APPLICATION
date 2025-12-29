package com.example.kti_pms;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kti_pms.databinding.ActivityMainBinding;
import com.google.android.material.bottomappbar.BottomAppBar;

import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.ScrollView;

import androidx.core.widget.NestedScrollView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private boolean isAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Ambil role
        String role = getIntent().getStringExtra("role");
        if ("admin".equals(role)) isAdmin = true;

        // Load fragment default
        loadFragment(isAdmin ?
                new com.example.kti_pms.Admin.home.HomeAdminFragment() :
                new com.example.kti_pms.ui.home.HomeFragment());

        // Bottom Navigation
        binding.buttomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.navigation_home) {
                loadFragment(isAdmin ?
                        new com.example.kti_pms.Admin.home.HomeAdminFragment() :
                        new com.example.kti_pms.ui.home.HomeFragment());
            } else if (id == R.id.navigation_data) {
                loadFragment(isAdmin ?
                        new com.example.kti_pms.Admin.data.DataAdminFragment() :
                        new com.example.kti_pms.ui.data.DataFragment());
            } else if (id == R.id.navigation_scan) {
                loadFragment(isAdmin ?
                        new com.example.kti_pms.Admin.scan.ScanAdminFragment() :
                        new com.example.kti_pms.ui.scan.ScanFragment());
            } else if (id == R.id.navigation_market) {
                loadFragment(isAdmin ?
                        new com.example.kti_pms.Admin.market.MarketAdminFragment() :
                        new com.example.kti_pms.ui.market.MarketFragment());
            } else if (id == R.id.navigation_profile) {
                loadFragment(isAdmin ?
                        new com.example.kti_pms.Admin.profile.ProfileAdminFragment() :
                        new com.example.kti_pms.ui.profile.ProfileFragment());
            }

            return true;
        });

        // FAB
        binding.fabScan.setOnClickListener(v -> {
            binding.buttomNavigation.setSelectedItemId(R.id.navigation_scan);
            loadFragment(isAdmin ?
                    new com.example.kti_pms.Admin.scan.ScanAdminFragment() :
                    new com.example.kti_pms.ui.scan.ScanFragment());
        });

        // fragment_container tidak boleh memotong padding
        View container = findViewById(R.id.fragment_container);
        if (container instanceof ViewGroup) {
            ((ViewGroup) container).setClipToPadding(false);
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .runOnCommit(() -> applySafeBottomPaddingToFragment(fragment))
                .commit();
    }

    private void applySafeBottomPaddingToFragment(@Nullable Fragment fragment) {
        if (fragment == null) return;
        View root = fragment.getView();
        if (root == null) return;

        root.post(() -> {
            int navHeight = getNavAreaHeightPx();
            if (navHeight <= 0) navHeight = dpToPx(140);

            View scrollable = findScrollableChild(root);

            if (scrollable != null) {
                ViewGroup vg = (scrollable instanceof ViewGroup) ? (ViewGroup) scrollable : null;

                if (vg != null) vg.setClipToPadding(false);

                scrollable.setPadding(
                        scrollable.getPaddingLeft(),
                        scrollable.getPaddingTop(),
                        scrollable.getPaddingRight(),
                        navHeight
                );
            } else {
                root.setPadding(
                        root.getPaddingLeft(),
                        root.getPaddingTop(),
                        root.getPaddingRight(),
                        navHeight
                );
            }

            root.requestLayout();
        });
    }

    @Nullable
    private View findScrollableChild(View v) {
        if (v == null) return null;

        if (v instanceof RecyclerView ||
                v instanceof NestedScrollView ||
                v instanceof ScrollView ||
                v instanceof ListView ||
                v instanceof AdapterView ||
                v instanceof SwipeRefreshLayout) {
            return v;
        }

        if (!(v instanceof ViewGroup)) return null;

        ViewGroup vg = (ViewGroup) v;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            View found = findScrollableChild(child);
            if (found != null) return found;
        }
        return null;
    }

    private int getNavAreaHeightPx() {
        View bottomArea = findViewById(R.id.bottom_area);
        if (bottomArea == null) return 0;

        int h = bottomArea.getHeight();
        if (h > 0) return h;

        bottomArea.measure(
                View.MeasureSpec.UNSPECIFIED,
                View.MeasureSpec.UNSPECIFIED
        );
        return bottomArea.getMeasuredHeight();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
