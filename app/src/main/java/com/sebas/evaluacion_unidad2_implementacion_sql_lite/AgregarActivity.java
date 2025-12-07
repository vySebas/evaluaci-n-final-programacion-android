package com.sebas.evaluacion_unidad2_implementacion_sql_lite;

import android.app.DatePickerDialog;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class AgregarActivity extends AppCompatActivity {

    // se inicializa el calendario
    Calendar calendario = Calendar.getInstance();
    // se declaran variables
    EditText txtTitulo, txtDescripcion, inputFecha;
    Spinner spinnerPrioridad;
    Button btnAgregar, btnVolver;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_agregar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        // Guardando los objetos UI en sus variables
        btnVolver = findViewById(R.id.btnVolver);
        txtTitulo = findViewById(R.id.txtTitulo);
        txtDescripcion = findViewById(R.id.txtDescripcion);
        inputFecha = findViewById(R.id.inputFecha);
        spinnerPrioridad = findViewById(R.id.spinnerPrioridad);
        btnAgregar = findViewById(R.id.btnAgregar);

        // boton volver
        btnVolver.setOnClickListener(v -> {
            // redirecciona a ListarActivity
            finish();
        });
        // fin boton volver

        // calendario
        inputFecha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarCalendario();
            }
        });
        // fin calendario

        // spinner Prioridad
        String[] prioridad = {"Baja", "Media", "Alta"};

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, prioridad);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerPrioridad.setAdapter(spinnerAdapter);
        // fin spinnerPrioridad

        // boton Agregar
        btnAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                registrarTarea();
            }
        });
    }
    // fin onCreate

    // metodo para mostrar calendario
    private void mostrarCalendario() {
        // Obtenemos la fecha actual para mostrarla seleccionada al abrir
        int anio = calendario.get(Calendar.YEAR);
        int mes = calendario.get(Calendar.MONTH);
        int dia = calendario.get(Calendar.DAY_OF_MONTH);

        // Creamos calendario
        DatePickerDialog datePicker = new DatePickerDialog(
                AgregarActivity.this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        // se formatea la fecha seleccionada
                        String fechaSeleccionada = String.format("%d-%02d-%02d", year, (month + 1), dayOfMonth);

                        // Ponemos el texto en el EditText
                        inputFecha.setText(fechaSeleccionada);
                    }
                },
                anio, mes, dia
        );
        // Se muestra el calendario
        datePicker.show();
    }

    // Metodo para insertar en la BD
    private void registrarTarea() {
        String titulo = txtTitulo.getText().toString();
        String tarea = txtDescripcion.getText().toString();
        String fecha = inputFecha.getText().toString();
        String prioridad = spinnerPrioridad.getSelectedItem().toString();

        if (!titulo.isEmpty() && !fecha.isEmpty()) {

            // 1. Crear un Mapa de datos (Equivalente a preparar los valores del INSERT)
            // Las claves ("titulo", "tarea"...) serán los nombres de los campos en Firestore
            Map<String, Object> nuevaTarea = new HashMap<>();
            nuevaTarea.put("titulo", titulo);
            nuevaTarea.put("tarea", tarea);
            nuevaTarea.put("fecha", fecha);
            nuevaTarea.put("prioridad", prioridad);
            // Puedes añadir un campo timestamp si quieres ordenar por fecha de creación real
            // nuevaTarea.put("creado_en", System.currentTimeMillis());

            // 2. Enviar a la colección "tasklist"
            db.collection("tasklist")
                    .add(nuevaTarea)
                    .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                        @Override
                        public void onSuccess(DocumentReference documentReference) {
                            // SI TODO SALE BIEN:
                            Toast.makeText(AgregarActivity.this, "Tarea guardada en Nube (ID: " + documentReference.getId() + ")", Toast.LENGTH_SHORT).show();

                            // Limpiamos y cerramos solo cuando se confirma el éxito
                            finish();
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            // SI ALGO FALLA (Ej. Sin internet y sin persistencia):
                            Toast.makeText(AgregarActivity.this, "Error al guardar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });

        } else {
            Toast.makeText(this, "Debes completar todos los campos", Toast.LENGTH_SHORT).show();
        }
    }
}
