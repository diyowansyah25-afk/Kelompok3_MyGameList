package com.kelompok3.mygamelist.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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

import com.kelompok3.mygamelist.R;
import com.kelompok3.mygamelist.ui.LoginActivity;

public class ProfileFragment extends Fragment {

    private TextView tvUsername;
    private Button btnLogout;
    private SharedPreferences sharedPreferences;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        tvUsername = view.findViewById(R.id.tv_profile_username);
        btnLogout = view.findViewById(R.id.btn_logout);


        sharedPreferences = getActivity().getSharedPreferences("MyGameListPrefs", Context.MODE_PRIVATE);

        loadUserProfile();

        btnLogout.setOnClickListener(v -> logoutUser());

        return view;
    }

    private void loadUserProfile() {
        String username = sharedPreferences.getString("LOGGED_IN_USERNAME", "User");
        tvUsername.setText("Hai, " + username);
    }

    private void logoutUser() {

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove("IS_LOGGED_IN");
        editor.remove("LOGGED_IN_USERNAME");


        editor.commit();

        Toast.makeText(getContext(), "Berhasil logout", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(getActivity(), LoginActivity.class);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}

