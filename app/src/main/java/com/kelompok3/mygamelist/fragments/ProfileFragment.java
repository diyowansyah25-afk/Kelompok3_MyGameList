package com.kelompok3.mygamelist.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.kelompok3.mygamelist.R;
import com.kelompok3.mygamelist.db.DatabaseHelper; // Kita butuh ini untuk hitung favorite
import com.kelompok3.mygamelist.models.Game;
import com.kelompok3.mygamelist.ui.LoginActivity;

import java.util.List;

public class ProfileFragment extends Fragment {

    private TextView tvGreetingName, tvFullEmail, tvFavCount;
    private Button btnLogout;

    private FirebaseAuth mAuth;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Inisialisasi View
        tvGreetingName = view.findViewById(R.id.tv_greeting_name);
        tvFullEmail = view.findViewById(R.id.tv_full_email);
        tvFavCount = view.findViewById(R.id.tv_fav_count);
        btnLogout = view.findViewById(R.id.btn_logout);

        // Inisialisasi Firebase & Database
        mAuth = FirebaseAuth.getInstance();
        dbHelper = new DatabaseHelper(getContext());

        // Setup Tombol Logout
        btnLogout.setOnClickListener(v -> logoutUser());

        return view;
    }

    // Gunakan onResume agar saat user kembali dari tab lain, datanya ter-refresh otomatis
    @Override
    public void onResume() {
        super.onResume();
        updateUI();
    }

    private void updateUI() {
        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null) {
            String email = user.getEmail();

            // 1. Tampilkan Full Email
            tvFullEmail.setText(email);

            // 2. Logic "Professional": Ambil nama sebelum @gmail.com
            // Contoh: diyowansyah@gmail.com -> Hai, Diyowansyah
            String nickname = "User";
            if (email != null && email.contains("@")) {
                nickname = email.substring(0, email.indexOf("@"));
                // Opsional: Bikin huruf depan kapital
                nickname = capitalizeFirstLetter(nickname);
            }
            tvGreetingName.setText("Hai, " + nickname);

        }

        // 3. Logic "Widget Favorite": Ambil jumlah data real-time dari SQLite
        List<Game> favoriteGames = dbHelper.getFavoriteGames();
        int count = favoriteGames.size();

        tvFavCount.setText(count + " Games");
    }

    // Fungsi tambahan biar huruf depan Kapital (estetika)
    private String capitalizeFirstLetter(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    private void logoutUser() {
        mAuth.signOut();
        Toast.makeText(getContext(), "Berhasil logout", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}