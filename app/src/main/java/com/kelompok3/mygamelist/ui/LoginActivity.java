package com.kelompok3.mygamelist.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.kelompok3.mygamelist.R;
import com.kelompok3.mygamelist.db.DatabaseHelper;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister;

    // Variabel Firebase
    private FirebaseAuth mAuth;

    // DatabaseHelper tetap dipanggil HANYA untuk inisialisasi data Game, bukan User
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inisialisasi Firebase
        mAuth = FirebaseAuth.getInstance();

        // Cek apakah user sudah login sebelumnya? (Auto Login)
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // User sudah login, langsung ke Main
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        // Inisialisasi Data Game (Biar game tetap muncul)
        dbHelper = new DatabaseHelper(this);
        dbHelper.checkAndPopulateInitialData();

        etEmail = findViewById(R.id.et_username); // XML id tetap et_username, tapi fungsinya jadi email
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvRegister = findViewById(R.id.tv_register);

        btnLogin.setOnClickListener(v -> loginUser());

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email dan password tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validasi format email (opsional tapi disarankan)
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Format email salah", Toast.LENGTH_SHORT).show();
            return;
        }

        // PROSES LOGIN FIREBASE
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Login sukses
                        Toast.makeText(LoginActivity.this, "Login berhasil!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        // Login gagal
                        Toast.makeText(LoginActivity.this, "Login gagal: Periksa Email/Password",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}