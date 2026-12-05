package com.example.evidenciacesba1;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.io.ByteArrayOutputStream;

public class MainActivity extends AppCompatActivity {

    // Elementos de la pantalla
    private ImageView imgFoto;
    private Button btnTomarFoto;
    private Button btnGuardar;
    private Button btnMisEvidencias;

    private EditText edtTitulo;
    private EditText edtDescripcion;

    private TextView txtEstado;

    // Aquí se guarda temporalmente la fotografía
    private Bitmap fotografiaBitmap;


    // -----------------------------------------
    // PERMISO DE CÁMARA
    // -----------------------------------------

    private final ActivityResultLauncher<String> launcherPermiso =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {

                        if (isGranted) {

                            abrirCamara();

                        } else {

                            Toast.makeText(
                                    MainActivity.this,
                                    "Permiso de cámara denegado",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );


    // -----------------------------------------
    // RESULTADO DE LA CÁMARA
    // -----------------------------------------

    private final ActivityResultLauncher<Intent> launcherCamara =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    resultado -> {

                        if (resultado.getResultCode() == RESULT_OK) {

                            Intent datos = resultado.getData();

                            if (datos != null &&
                                    datos.getExtras() != null) {

                                fotografiaBitmap =
                                        (Bitmap) datos.getExtras().get("data");

                                // Mostrar fotografía
                                imgFoto.setImageBitmap(
                                        fotografiaBitmap
                                );

                                txtEstado.setText(
                                        "Fotografía capturada con éxito"
                                );

                                Toast.makeText(
                                        MainActivity.this,
                                        "Fotografía capturada",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }

                        } else {

                            txtEstado.setText(
                                    "La fotografía fue cancelada"
                            );

                            Toast.makeText(
                                    MainActivity.this,
                                    "Operación cancelada",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );


    // -----------------------------------------
    // CREAR LA PANTALLA
    // -----------------------------------------

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);


        // -----------------------------------------
        // CONECTAR JAVA CON EL XML
        // -----------------------------------------

        imgFoto = findViewById(R.id.imgFoto);

        btnTomarFoto =
                findViewById(R.id.btnTomarFoto);

        btnGuardar =
                findViewById(R.id.btnGuardar);

        btnMisEvidencias =
                findViewById(R.id.btnMisEvidencias);

        edtTitulo =
                findViewById(R.id.edtTitulo);

        edtDescripcion =
                findViewById(R.id.edtDescripcion);

        txtEstado =
                findViewById(R.id.txtEstado);


        // -----------------------------------------
        // BOTÓN TOMAR FOTOGRAFÍA
        // -----------------------------------------

        btnTomarFoto.setOnClickListener(
                v -> verificarPermisoYCamara()
        );


        // -----------------------------------------
        // BOTÓN GUARDAR
        // -----------------------------------------

        btnGuardar.setOnClickListener(
                v -> guardarEvidencia()
        );


        // -----------------------------------------
        // BOTÓN MIS EVIDENCIAS
        // -----------------------------------------

        btnMisEvidencias.setOnClickListener(
                v -> {

                    Intent intent =
                            new Intent(
                                    MainActivity.this,
                                    MisEvidenciasActivity.class
                            );

                    startActivity(intent);
                }
        );
    }


    // -----------------------------------------
    // VERIFICAR PERMISO DE CÁMARA
    // -----------------------------------------

    private void verificarPermisoYCamara() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED) {

            abrirCamara();

        } else {

            launcherPermiso.launch(
                    Manifest.permission.CAMERA
            );
        }
    }


    // -----------------------------------------
    // ABRIR CÁMARA
    // -----------------------------------------

    private void abrirCamara() {

        Intent intentCamara =
                new Intent(
                        MediaStore.ACTION_IMAGE_CAPTURE
                );

        launcherCamara.launch(intentCamara);
    }


    // -----------------------------------------
    // GUARDAR EVIDENCIA
    // -----------------------------------------

    private void guardarEvidencia() {

        // Obtener título
        String titulo =
                edtTitulo.getText()
                        .toString()
                        .trim();


        // Obtener descripción
        String descripcion =
                edtDescripcion.getText()
                        .toString()
                        .trim();


        // -----------------------------------------
        // COMPROBAR FOTOGRAFÍA
        // -----------------------------------------

        if (fotografiaBitmap == null) {

            Toast.makeText(
                    MainActivity.this,
                    "Debes tomar una foto primero",
                    Toast.LENGTH_SHORT
            ).show();

            txtEstado.setText(
                    "Error: falta tomar la fotografía"
            );

            return;
        }


        // -----------------------------------------
        // COMPROBAR TÍTULO
        // -----------------------------------------

        if (titulo.isEmpty()) {

            edtTitulo.setError(
                    "Escribe un título"
            );

            Toast.makeText(
                    MainActivity.this,
                    "El título es obligatorio",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }


        // -----------------------------------------
        // COMPROBAR DESCRIPCIÓN
        // -----------------------------------------

        if (descripcion.isEmpty()) {

            edtDescripcion.setError(
                    "Escribe una descripción"
            );

            Toast.makeText(
                    MainActivity.this,
                    "La descripción es obligatoria",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }


        // -----------------------------------------
        // CONVERTIR LA FOTO
        // -----------------------------------------

        String fotografiaTexto =
                convertirBitmapAString(
                        fotografiaBitmap
                );


        // -----------------------------------------
        // CREAR ALMACENAMIENTO
        // -----------------------------------------

        SharedPreferences preferencias =
                getSharedPreferences(
                        "evidencias",
                        MODE_PRIVATE
                );


        // Saber cuántas evidencias existen
        int cantidad =
                preferencias.getInt(
                        "cantidad",
                        0
                );


        // Crear número de la nueva evidencia
        int numeroEvidencia =
                cantidad + 1;


        // -----------------------------------------
        // GUARDAR LOS DATOS
        // -----------------------------------------

        SharedPreferences.Editor editor =
                preferencias.edit();


        editor.putString(
                "titulo_" + numeroEvidencia,
                titulo
        );


        editor.putString(
                "descripcion_" + numeroEvidencia,
                descripcion
        );


        editor.putString(
                "foto_" + numeroEvidencia,
                fotografiaTexto
        );


        editor.putInt(
                "cantidad",
                numeroEvidencia
        );


        // Confirmar almacenamiento
        editor.apply();


        // -----------------------------------------
        // MENSAJE DE ÉXITO
        // -----------------------------------------

        txtEstado.setText(
                "Evidencia guardada: " + titulo
        );


        Toast.makeText(
                MainActivity.this,
                "¡Evidencia guardada correctamente!",
                Toast.LENGTH_LONG
        ).show();


        // -----------------------------------------
        // LIMPIAR FORMULARIO
        // -----------------------------------------

        edtTitulo.setText("");

        edtDescripcion.setText("");

        imgFoto.setImageResource(
                android.R.drawable.ic_menu_gallery
        );

        fotografiaBitmap = null;
    }


    // -----------------------------------------
    // CONVERTIR FOTO A TEXTO
    // -----------------------------------------

    private String convertirBitmapAString(
            Bitmap bitmap
    ) {

        ByteArrayOutputStream stream =
                new ByteArrayOutputStream();


        bitmap.compress(
                Bitmap.CompressFormat.JPEG,
                70,
                stream
        );


        byte[] bytes =
                stream.toByteArray();


        return Base64.encodeToString(
                bytes,
                Base64.DEFAULT
        );
    }
}