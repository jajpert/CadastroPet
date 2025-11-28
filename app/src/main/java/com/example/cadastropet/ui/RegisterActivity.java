package com.example.cadastropet.ui;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.cadastropet.R;
import com.example.cadastropet.viewmodel.AuthViewModel;

public class RegisterActivity extends AppCompatActivity {

    private EditText editName, editEmail, editPassword;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        findViewById(R.id.btnRegister).setOnClickListener(v -> {
            String name = editName.getText().toString();
            String email = editEmail.getText().toString();
            String pass = editPassword.getText().toString();

            boolean ok = viewModel.register(name, email, pass);

            if (ok) {
                Toast.makeText(this, "Cadastro realizado!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "E-mail já cadastrado!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
