package com.sebas.evaluacion_unidad2_implementacion_sql_lite;

import android.os.Bundle;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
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

        // se crea o abre la base de datos
        SQLiteDatabase bd = openOrCreateDatabase("bd_tasklist", Context.MODE_PRIVATE, null);

        // si no existe la tabla, crea la tabla tasklist con los campos correspondientes
        bd.execSQL("CREATE TABLE IF NOT EXISTS tasklist (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "titulo VARCHAR, " +
                "tarea VARCHAR, " +
                "fecha TEXT, " +
                "prioridad VARCHAR)");


        // se habilita el modo estricto para permitir operaciones
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        // se crea un hilo para iniciar la actividad ListarActivity después de 5 segundos
        new Thread(new Runnable() {
            @Override
            public void run() {
                // se espera 5 segundos antes de iniciar la actividad
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                // se inicia la actividad ListarActivity
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Intent intent = new Intent(MainActivity.this, ListarActivity.class);
                        startActivity(intent);
                        finish();
                    }
                });
            }
        }).start();
    }
}