package com.example.evidenciacesba1;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MisEvidenciasActivity extends AppCompatActivity {

    private LinearLayout contenedorEvidencias;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_mis_evidencias);

        contenedorEvidencias =
                findViewById(R.id.contenedorEvidencias);

        mostrarEvidencias();
    }

    private void mostrarEvidencias() {

        SharedPreferences preferencias =
                getSharedPreferences(
                        "evidencias",
                        MODE_PRIVATE
                );

        int cantidad =
                preferencias.getInt("cantidad", 0);

        // Si no hay evidencias
        if (cantidad == 0) {

            TextView mensaje =
                    new TextView(this);

            mensaje.setText(
                    "Todavía no tienes evidencias guardadas."
            );

            mensaje.setTextSize(18);
            mensaje.setPadding(
                    20,
                    30,
                    20,
                    30
            );

            contenedorEvidencias.addView(
                    mensaje
            );

            return;
        }

        // Mostrar todas las evidencias
        for (int i = 1; i <= cantidad; i++) {

            String titulo =
                    preferencias.getString(
                            "titulo_" + i,
                            ""
                    );

            String descripcion =
                    preferencias.getString(
                            "descripcion_" + i,
                            ""
                    );

            TextView evidencia =
                    new TextView(this);

            evidencia.setText(
                    "📌 " + titulo +
                            "\n\nDescripción: " +
                            descripcion
            );

            evidencia.setTextSize(17);

            evidencia.setPadding(
                    20,
                    20,
                    20,
                    20
            );

            contenedorEvidencias.addView(
                    evidencia
            );
        }
    }
}