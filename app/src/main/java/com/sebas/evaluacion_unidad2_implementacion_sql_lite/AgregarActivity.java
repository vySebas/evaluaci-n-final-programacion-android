package com.sebas.evaluacion_unidad2_implementacion_sql_lite;

import java.util.Calendar;

import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.app.DatePickerDialog;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AgregarActivity extends AppCompatActivity {

    // se inicializa el calendario
    Calendar calendario = Calendar.getInstance();
    // se declaran variables
    EditText txtTitulo, txtDescripcion, inputFecha;
    Spinner spinnerPrioridad;
    Button btnAgregar, btnVolver;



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
        // OJO: En tu tabla la columna se llama 'tarea', aquí tomamos el valor del campo descripción
        String tarea = txtDescripcion.getText().toString();
        String fecha = inputFecha.getText().toString();
        String prioridad = spinnerPrioridad.getSelectedItem().toString();

        if (!titulo.isEmpty() && !fecha.isEmpty()) {
            try {
                // 1. Abrimos la BD igual que en tu MainActivity
                SQLiteDatabase bd = openOrCreateDatabase("bd_tasklist", Context.MODE_PRIVATE, null);

                // 2. Creamos la sentencia SQL
                // Nota: Cambié el campo 'descripcion' por 'tarea' para coincidir con tu CREATE TABLE
                String sql = "INSERT INTO tasklist (titulo, tarea, fecha, prioridad) VALUES (?, ?, ?, ?)";

                // 2. Creamos un arreglo de Objetos con los datos en EL MISMO ORDEN que los ?
                Object[] argumentos = {titulo, tarea, fecha, prioridad};

                // 3. Ejecutamos
                bd.execSQL(sql, argumentos);

                // 4. Cerramos conexión y avisamos
                bd.close();
                Toast.makeText(this, "Tarea guardada exitosamente", Toast.LENGTH_SHORT).show();

                // Limpiar campos
                txtTitulo.setText("");
                txtDescripcion.setText("");
                inputFecha.setText("");
                spinnerPrioridad.setSelection(0);

                finish();
            } catch (Exception e) {
                Toast.makeText(this, "Error al guardar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Debes completar todos los campos", Toast.LENGTH_SHORT).show();
        }
    }
}
