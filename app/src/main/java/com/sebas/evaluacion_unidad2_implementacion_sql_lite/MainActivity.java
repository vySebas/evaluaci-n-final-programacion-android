package com.sebas.evaluacion_unidad2_implementacion_sql_lite;

import android.os.Bundle;
// import android.content.Context; // Ya no se usa explícitamente Context aquí
import android.content.Intent;
// ELIMINADA: import android.database.sqlite.SQLiteDatabase;
import android.os.StrictMode;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // NOTA: Con Firebase, las peticiones son asíncronas por defecto,
        // por lo que este StrictMode ya no es tan crítico como en otras conexiones,
        // pero dejarlo no hace daño.
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        // Hilo de 5 segundos (Splash Screen)
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        // Redirigimos a ListarActivity (que ya tiene Firebase implementado)
                        Intent intent = new Intent(MainActivity.this, ListarActivity.class);
                        startActivity(intent);
                        finish();
                    }
                });
            }
        }).start();
    }
}