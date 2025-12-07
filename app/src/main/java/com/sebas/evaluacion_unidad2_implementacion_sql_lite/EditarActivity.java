package com.sebas.evaluacion_unidad2_implementacion_sql_lite;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// FIREBASE: Imports
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class EditarActivity extends AppCompatActivity {

    EditText txtTitulo, txtDescripcion, inputFecha;
    Spinner spinnerPrioridad;
    Button btnAplicarCambios, btnVolver;
    String[] opciones = {"Baja", "Media", "Alta"};

    // FIREBASE: El ID ahora es String
    String idTarea;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_editar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // FIREBASE: Inicializar
        db = FirebaseFirestore.getInstance();

        txtTitulo = findViewById(R.id.txtTitulo);
        txtDescripcion = findViewById(R.id.txtDescripcion);
        inputFecha = findViewById(R.id.inputFecha);
        spinnerPrioridad = findViewById(R.id.spinnerPrioridad);
        btnAplicarCambios = findViewById(R.id.btnAplicarCambios);
        btnVolver = findViewById(R.id.btnVolver);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, opciones);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPrioridad.setAdapter(adapter);

        inputFecha.setOnClickListener(v -> mostrarCalendario());

        // FIREBASE: Obtener ID como String.
        // Nota: Asegúrate de que quien llama a esta activity use "id_tarea" como clave
        idTarea = getIntent().getStringExtra("id_tarea");

        // Validamos que venga el ID
        if (idTarea != null && !idTarea.isEmpty()) {
            cargarDatosEnFormulario(idTarea);
        } else {
            Toast.makeText(this, "Error: No se recibió el ID", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnAplicarCambios.setOnClickListener(v -> actualizarTarea());
        btnVolver.setOnClickListener(v -> finish());
    }

    // FIREBASE: Cargar datos desde la nube (SELECT * WHERE ID = ...)
    private void cargarDatosEnFormulario(String id) {
        db.collection("tasklist").document(id).get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        if (documentSnapshot.exists()) {
                            // Ponemos los textos obteniéndolos del documento
                            txtTitulo.setText(documentSnapshot.getString("titulo"));
                            txtDescripcion.setText(documentSnapshot.getString("tarea"));
                            inputFecha.setText(documentSnapshot.getString("fecha"));

                            String prioridadGuardada = documentSnapshot.getString("prioridad");
                            spinnerPrioridad.setSelection(obtenerIndicePrioridad(prioridadGuardada));
                        } else {
                            Toast.makeText(EditarActivity.this, "La tarea no existe", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(EditarActivity.this, "Error al cargar: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private int obtenerIndicePrioridad(String valor) {
        if (valor == null) return 0; // Protección contra nulos
        for (int i = 0; i < opciones.length; i++) {
            if (opciones[i].equals(valor)) {
                return i;
            }
        }
        return 0;
    }

    // FIREBASE: Actualizar datos en la nube (UPDATE ...)
    private void actualizarTarea() {
        String titulo = txtTitulo.getText().toString();
        String tarea = txtDescripcion.getText().toString();
        String fecha = inputFecha.getText().toString();
        String prioridad = spinnerPrioridad.getSelectedItem().toString();

        if (!titulo.isEmpty() && !fecha.isEmpty()) {
            // Creamos un mapa con los datos a actualizar
            Map<String, Object> datosActualizados = new HashMap<>();
            datosActualizados.put("titulo", titulo);
            datosActualizados.put("tarea", tarea);
            datosActualizados.put("fecha", fecha);
            datosActualizados.put("prioridad", prioridad);

            // Usamos .update() para modificar el documento existente
            db.collection("tasklist").document(idTarea)
                    .update(datosActualizados)
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            Toast.makeText(EditarActivity.this, "Actualizado correctamente", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Toast.makeText(EditarActivity.this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                        }
                    });

        } else {
            Toast.makeText(this, "No dejes el título vacío", Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarCalendario() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String fechaSel = String.format("%d-%02d-%02d", year, (month + 1), dayOfMonth);
            inputFecha.setText(fechaSel);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        datePicker.show();
    }
}