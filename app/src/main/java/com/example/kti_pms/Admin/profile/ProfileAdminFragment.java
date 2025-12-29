package com.example.kti_pms.Admin.profile;

import androidx.lifecycle.ViewModelProvider;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.kti_pms.Admin.profile.isi.BantuanAdmin;
import com.example.kti_pms.R;

public class ProfileAdminFragment extends Fragment {

    private ProfileAdminViewModel mViewModel;

    private TextView tvEmail, tvName;
    private ImageView imgProfile;

    private LinearLayout btnHelp, btnLogout;

    public static ProfileAdminFragment newInstance() {
        return new ProfileAdminFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile_admin, container, false);

        // AMBIL KOMPONEN
        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        imgProfile = view.findViewById(R.id.imgProfile);

        btnHelp = view.findViewById(R.id.btnHelp);
        btnLogout = view.findViewById(R.id.btnLogout);

        // DATA USER
        SharedPreferences shared = requireActivity()
                .getSharedPreferences("USER_DATA", Context.MODE_PRIVATE);

        String email = shared.getString("email", "Tidak ada email");
        String nama = shared.getString("name", "Admin 1");
        String img = shared.getString("image_uri", null);

        // SET TEXT
        tvEmail.setText(email);
        tvName.setText(nama);

        // SET FOTO PROFIL
        if (img != null) {
            imgProfile.setImageURI(Uri.parse(img));
        } else {
            imgProfile.setImageResource(R.drawable.admin); // default
        }

        // TOMBOL BANTUAN
        btnHelp.setOnClickListener(v -> {
            Intent i = new Intent(requireActivity(), BantuanAdmin.class);
            startActivity(i);
        });

        // TOMBOL LOGOUT
        btnLogout.setOnClickListener(v -> {
            SharedPreferences.Editor editor = shared.edit();
            editor.clear();
            editor.apply();

            Intent intent = new Intent(requireActivity(), com.example.kti_pms.Splash.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            requireActivity().finish();
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        // UPDATE DATA TERBARU
        SharedPreferences shared = requireActivity()
                .getSharedPreferences("USER_DATA", Context.MODE_PRIVATE);

        tvEmail.setText(shared.getString("email", "Tidak ada email"));
        tvName.setText(shared.getString("name", "Admin 1"));

        String img = shared.getString("image_uri", null);
        if (img != null) {
            imgProfile.setImageURI(Uri.parse(img));
        }
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(ProfileAdminViewModel.class);
    }
}
