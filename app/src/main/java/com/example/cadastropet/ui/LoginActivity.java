package com.example.cadastropet.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.cadastropet.R;
import com.example.cadastropet.viewmodel.AuthViewModel;

public class LoginActivity extends AppCompatActivity {

    private EditText editEmail, editPassword;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        findViewById(R.id.btnLogin).setOnClickListener(v -> {
            String email = editEmail.getText().toString();
            String pass = editPassword.getText().toString();

            if (viewModel.login(email, pass)) {

                int userId = viewModel.getUserIdByEmail(email);

                Intent intent = new Intent(this, PetsActivity.class);
                intent.putExtra("user_id", userId);

                startActivity(intent);
                finish();
            }
            else {
                Toast.makeText(this, "Credenciais incorretas", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.txtRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }
}
