package com.example.cadastropet.ui;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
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
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.cadastropet.R;
import com.example.cadastropet.database.AppDatabase;
import com.example.cadastropet.model.Pet;

import java.io.File;
import java.io.IOException;

public class AddPetActivity extends AppCompatActivity {

    private EditText edtNome;
    private ImageView imgFoto;
    private String fotoUri;

    private File fotoFile;

    private final int REQUEST_CAMERA = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pet);

        edtNome = findViewById(R.id.edtPetNome);
        imgFoto = findViewById(R.id.imgPreview);
        Button btnFoto = findViewById(R.id.btnFoto);
        Button btnSalvar = findViewById(R.id.btnSalvarPet);

        btnFoto.setOnClickListener(v -> abrirCamera());
        btnSalvar.setOnClickListener(v -> salvarPet());
    }

    private void abrirCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA);
        } else {
            executarCamera();
        }
    }

    private void executarCamera() {
        try {
            fotoFile = File.createTempFile(
                    "pet_foto_", ".jpg",
                    getExternalCacheDir()
            );
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        Uri uri = FileProvider.getUriForFile(
                this,
                "com.example.cadastropet.fileprovider",
                fotoFile
        );

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, uri);
        fotoUri = uri.toString();

        cameraLauncher.launch(intent);
    }

    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    imgFoto.setImageURI(Uri.parse(fotoUri));
                }
            });

    private void salvarPet() {
        String nome = edtNome.getText().toString();

        if (nome.isEmpty()) {
            edtNome.setError("Digite o nome");
            return;
        }
        int userId;
        Pet pet = new Pet(nome, fotoUri, userId=1);

        new Thread(() -> {
            AppDatabase.getInstance(this).petDao().insert(pet);
            enviarNotificacao();
            runOnUiThread(this::finish);
        }).start();
    }

    private void enviarNotificacao() {

        String canalId = "cadastro_pet";

        NotificationManager nm =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    canalId,
                    "Cadastro de Pets",
                    NotificationManager.IMPORTANCE_HIGH
            );
            nm.createNotificationChannel(canal);
        }

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, canalId)
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .setContentTitle("Pet cadastrado")
                        .setContentText("O pet foi salvo com sucesso!")
                        .setPriority(NotificationCompat.PRIORITY_HIGH);

        nm.notify(1, builder.build());
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            executarCamera();
        }
    }
}
