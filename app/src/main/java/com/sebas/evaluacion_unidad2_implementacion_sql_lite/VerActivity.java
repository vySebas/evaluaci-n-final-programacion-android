package com.sebas.evaluacion_unidad2_implementacion_sql_lite;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class VerActivity extends AppCompatActivity {

    TextView txtTitulo, txtDescripcion, txtFecha, txtPrioridad;
    Button btnEditar, btnEliminar, btnVolver;
    int idTarea;


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ver);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Guardando los objetos UI en sus variables
        txtTitulo = findViewById(R.id.txtTitulo);
        txtDescripcion = findViewById(R.id.txtDescripcion);
        txtFecha = findViewById(R.id.txtFecha);
        txtPrioridad = findViewById(R.id.txtPrioridad);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnVolver = findViewById(R.id.btnVolver);


        // Rescatando idtarea de la Acitivity anterior
        idTarea = getIntent().getIntExtra("id_tarea", 0);

        cargarDatos(idTarea);

        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        btnEliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mostrarDialogoConfirmacion();
            }
        });

        btnEditar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Redirigir a EditarActivity enviando el mismo ID
                Intent intent = new Intent(VerActivity.this, EditarActivity.class);
                intent.putExtra("ID_TAREA", idTarea);
                startActivity(intent);
            }
        });
    }
    // fin oncreate

    @Override
    protected void onResume() {
        super.onResume();
        cargarDatos(idTarea);
    }


    private void cargarDatos(int idTarea) {
        SQLiteDatabase bd = openOrCreateDatabase("bd_tasklist", Context.MODE_PRIVATE, null);

        Cursor cursor = bd.rawQuery("SELECT * FROM tasklist WHERE id = ?", new String[]{String.valueOf(idTarea)});

        if (cursor.moveToFirst()) {
            txtTitulo.setText(cursor.getString(cursor.getColumnIndexOrThrow("titulo")));
            if (!cursor.getString(cursor.getColumnIndexOrThrow("tarea")).isEmpty()){
                txtDescripcion.setText(cursor.getString(cursor.getColumnIndexOrThrow("tarea")));
            }
            else {
                txtDescripcion.setText("No hay descripción");
            }
            txtFecha.setText(cursor.getString(cursor.getColumnIndexOrThrow("fecha")));
            txtPrioridad.setText(cursor.getString(cursor.getColumnIndexOrThrow("prioridad")));
        } else {
            Toast.makeText(this, "Error al cargar la tarea", Toast.LENGTH_SHORT).show();
        }
        cursor.close();
        bd.close();
    }

    private void eliminarTarea() {
        SQLiteDatabase bd = openOrCreateDatabase("bd_tasklist", Context.MODE_PRIVATE, null);

        try {
            String sql = "DELETE FROM tasklist WHERE id = ?";
            bd.execSQL(sql, new Object[]{idTarea});

            Toast.makeText(this, "Tarea eliminada correctamente", Toast.LENGTH_SHORT).show();
            bd.close();

            finish();

        } catch (Exception e) {
            Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarDialogoConfirmacion(){
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Tarea")
                .setMessage("¿Estás seguro de que deseas eliminar esta tarea?")
                .setPositiveButton("Sí, eliminar", new DialogInterface.OnClickListener()  {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        eliminarTarea();
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener(){
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .show();

    }

}