package com.sebas.evaluacion_unidad2_implementacion_sql_lite;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull; // Importante
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// FIREBASE: Imports
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class VerActivity extends AppCompatActivity {

    TextView txtTitulo, txtDescripcion, txtFecha, txtPrioridad;
    Button btnEditar, btnEliminar, btnVolver;

    // FIREBASE: El ID es String
    String idTarea;
    FirebaseFirestore db;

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

        // FIREBASE: Inicializar
        db = FirebaseFirestore.getInstance();

        txtTitulo = findViewById(R.id.txtTitulo);
        txtDescripcion = findViewById(R.id.txtDescripcion);
        txtFecha = findViewById(R.id.txtFecha);
        txtPrioridad = findViewById(R.id.txtPrioridad);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnVolver = findViewById(R.id.btnVolver);

        // FIREBASE: Rescatar ID como String
        idTarea = getIntent().getStringExtra("id_tarea");

        // Validación de seguridad
        if (idTarea == null || idTarea.isEmpty()) {
            Toast.makeText(this, "Error: ID no encontrado", Toast.LENGTH_SHORT).show();
            finish();
            return; // Detenemos la ejecución
        }

        cargarDatos(idTarea);

        btnVolver.setOnClickListener(view -> finish());

        btnEliminar.setOnClickListener(view -> mostrarDialogoConfirmacion());

        btnEditar.setOnClickListener(view -> {
            Intent intent = new Intent(VerActivity.this, EditarActivity.class);
            // FIREBASE: Enviamos el ID como String usando la clave correcta (minúsculas)
            intent.putExtra("id_tarea", idTarea);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargamos los datos por si volvimos de EditarActivity
        if (idTarea != null) {
            cargarDatos(idTarea);
        }
    }

    // FIREBASE: Cargar datos (SELECT * FROM... WHERE ID...)
    private void cargarDatos(String id) {
        db.collection("tasklist").document(id).get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        if (documentSnapshot.exists()) {
                            // Asignamos los datos a los TextViews
                            txtTitulo.setText(documentSnapshot.getString("titulo"));
                            txtFecha.setText(documentSnapshot.getString("fecha"));
                            txtPrioridad.setText(documentSnapshot.getString("prioridad"));

                            // Manejo seguro de la descripción (puede venir nula)
                            String tareaDesc = documentSnapshot.getString("tarea");
                            if (tareaDesc != null && !tareaDesc.isEmpty()) {
                                txtDescripcion.setText(tareaDesc);
                            } else {
                                txtDescripcion.setText("No hay descripción");
                            }
                        } else {
                            Toast.makeText(VerActivity.this, "La tarea ya no existe", Toast.LENGTH_SHORT).show();
                            finish(); // Cerramos si se borró desde otro lado
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(VerActivity.this, "Error al cargar: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    // FIREBASE: Eliminar (DELETE FROM...)
    private void eliminarTarea() {
        db.collection("tasklist").document(idTarea)
                .delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(VerActivity.this, "Tarea eliminada correctamente", Toast.LENGTH_SHORT).show();
                        finish(); // Cerramos la actividad al terminar
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(VerActivity.this, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void mostrarDialogoConfirmacion(){
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Tarea")
                .setMessage("¿Estás seguro de que deseas eliminar esta tarea?")
                .setPositiveButton("Sí, eliminar", (dialog, which) -> eliminarTarea())
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }
}