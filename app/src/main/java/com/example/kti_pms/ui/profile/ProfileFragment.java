package com.example.kti_pms.ui.profile;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.signature.ObjectKey;
import com.bumptech.glide.request.RequestOptions;
import com.example.kti_pms.R;
import com.example.kti_pms.Splash;
import com.example.kti_pms.ui.profile.isi.BantuanUser;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileFragment extends Fragment {

    private static final String PREFS_NAME = "UserProfile";
    private static final String PREF_KEY_IMG_TS = "profile_updated_ts";

    private FirebaseAuth auth;
    private FirebaseFirestore firestore;

    private TextView tvName;
    private CircleImageView ivProfile;
    private LinearLayout btnMarketusr, btnProfileusr, btnHelpusr, btnLogoutUsr;

    private File profileFile;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(requireContext());
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        profileFile = new File(requireContext().getFilesDir(), "profile.jpg");
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvName = view.findViewById(R.id.tvName);
        ivProfile = view.findViewById(R.id.ivProfile);

        btnMarketusr = view.findViewById(R.id.btnMarketusr);
        btnProfileusr = view.findViewById(R.id.btnProfileusr);
        btnHelpusr = view.findViewById(R.id.btnHelpusr);
        btnLogoutUsr = view.findViewById(R.id.btnLogoutUsr);

        tvName.setText("Memuat...");
        loadUserData();

        // ➤ KE PENJUALAN
        btnMarketusr.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), com.example.kti_pms.ui.profile.isi.Penjualan.class)));

        // ➤ KE UBAH PROFILE
        btnProfileusr.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), com.example.kti_pms.ui.profile.isi.ChangeProfile.class)));

        // ➤ KE BANTUAN / PANDUAN
        btnHelpusr.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), com.example.kti_pms.ui.profile.isi.BantuanUser.class)));

        // ➤ LOGOUT
        btnLogoutUsr.setOnClickListener(v -> {
            auth.signOut();
            Intent i = new Intent(getActivity(), Splash.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            requireActivity().finish();
        });
    }

    private void loadUserData() {
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            tvName.setText("User");
            loadProfileImage();
            return;
        }

        firestore.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String nama = doc.getString("nama");
                        tvName.setText(nama != null && !nama.isEmpty() ? nama : doc.getString("email"));
                    } else {
                        tvName.setText("User");
                    }
                    loadProfileImage();
                })
                .addOnFailureListener(e -> {
                    tvName.setText("User");
                    loadProfileImage();
                });
    }

    private void loadProfileImage() {
        if (profileFile.exists()) {
            SharedPreferences pref = requireContext().getSharedPreferences(PREFS_NAME, requireContext().MODE_PRIVATE);
            long ts = pref.getLong(PREF_KEY_IMG_TS, profileFile.lastModified());

            Glide.with(requireContext())
                    .load(profileFile)
                    .signature(new ObjectKey(ts))
                    .apply(RequestOptions.circleCropTransform())
                    .into(ivProfile);
        } else {
            ivProfile.setImageResource(R.drawable.userprof);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserData();
    }
}
