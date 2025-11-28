package com.example.cadastropet.ui;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.example.cadastropet.R;
import com.example.cadastropet.model.Pet;
import com.example.cadastropet.viewmodel.PetViewModel;

import java.io.File;
import java.io.IOException;

public class EditPetActivity extends AppCompatActivity {

    private EditText edtNome;
    private ImageView imgPreview;
    private Button btnTirarFoto, btnSalvar, btnExcluir;

    private PetViewModel viewModel;
    private Pet currentPet;
    private String fotoPath;
    private File fotoFile;

    private int userId; // <<< Agora correto

    private final int REQ_CAMERA = 201;

    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), r -> {
                if (r.getResultCode() == RESULT_OK && fotoPath != null) {
                    imgPreview.setImageBitmap(BitmapFactory.decodeFile(fotoPath));
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_pet);

        edtNome = findViewById(R.id.editNomePet);
        imgPreview = findViewById(R.id.imgPreviewEdit);
        btnTirarFoto = findViewById(R.id.btnTirarFoto);
        btnSalvar = findViewById(R.id.btnSalvarEdit);
        btnExcluir = findViewById(R.id.btnExcluir);

        viewModel = new ViewModelProvider(this).get(PetViewModel.class);

        userId = getIntent().getIntExtra("user_id", -1);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        102
                );
            }
        }

        Intent i = getIntent();
        int petId = i.getIntExtra("pet_id", -1);

        if (petId != -1) {

            currentPet = new Pet(
                    i.getStringExtra("pet_nome"),
                    i.getStringExtra("pet_foto"),
                    userId
            );
            currentPet.setId(petId);

            edtNome.setText(currentPet.getNome());
            fotoPath = currentPet.getFotoUri();

            if (fotoPath != null) {
                imgPreview.setImageURI(Uri.parse(fotoPath));
            }

            btnExcluir.setEnabled(true);
            btnExcluir.setAlpha(1f);

        } else {
            currentPet = null;
            btnExcluir.setEnabled(false);
            btnExcluir.setAlpha(0.5f);
        }

        btnTirarFoto.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.CAMERA}, REQ_CAMERA);
            } else {
                openCamera();
            }
        });

        btnSalvar.setOnClickListener(v -> saveAndFinish());
        btnExcluir.setOnClickListener(v -> confirmarExclusao());
    }

    private void openCamera() {
        try {
            fotoFile = File.createTempFile(
                    "pet_edit_" + System.currentTimeMillis(),
                    ".jpg",
                    getExternalCacheDir()
            );
            fotoPath = fotoFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        Uri uri = FileProvider.getUriForFile(
                this,
                "com.example.cadastropet.fileprovider",
                fotoFile
        );

        Intent it = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        it.putExtra(MediaStore.EXTRA_OUTPUT, uri);
        cameraLauncher.launch(it);
    }

    private void saveAndFinish() {

        String nome = edtNome.getText().toString().trim();

        if (nome.isEmpty()) {
            edtNome.setError("Informe o nome");
            return;
        }

        if (currentPet == null) {

            Pet novo = new Pet(nome, fotoPath, userId);
            viewModel.insert(novo);

            enviarNotificacao("Um novo pet foi cadastrado!");

        } else {

            currentPet.setNome(nome);
            currentPet.setFotoUri(fotoPath);
            currentPet.setUserId(userId); // <<< IMPORTANTE!

            viewModel.updatePet(currentPet);

            enviarNotificacao("O pet foi atualizado!");
        }

        setResult(RESULT_OK);
        finish();
    }

    private void confirmarExclusao() {
        if (currentPet == null) return;

        new AlertDialog.Builder(this)
                .setTitle("Excluir pet")
                .setMessage("Tem certeza que deseja excluir este pet?")
                .setPositiveButton("Excluir", (dialog, which) -> excluirPet())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluirPet() {
        if (currentPet != null) {
            viewModel.deletePet(currentPet);
            enviarNotificacao("Um pet foi excluído!");
            setResult(RESULT_OK);
            finish();
        }
    }

    private void enviarNotificacao(String mensagem) {

        String canalId = "cadastro_pet";

        NotificationManager nm =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    canalId,
                    "Notificações de Pets",
                    NotificationManager.IMPORTANCE_HIGH
            );
            nm.createNotificationChannel(canal);
        }

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, canalId)
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .setContentTitle("Cadastro de Pets")
                        .setContentText(mensagem)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

        nm.notify((int) System.currentTimeMillis(), builder.build());
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQ_CAMERA &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        }
    }
}
