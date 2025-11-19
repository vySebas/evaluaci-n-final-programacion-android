package com.sebas.evaluacion_unidad2_implementacion_sql_lite;

import android.app.DatePickerDialog;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;

public class EditarActivity extends AppCompatActivity {

    EditText txtTitulo, txtDescripcion, inputFecha;
    Spinner spinnerPrioridad;
    Button btnAplicarCambios, btnVolver;
    String[] opciones = {"Baja", "Media", "Alta"};
    int idTarea;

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

        // Guardando los objetos UI en sus variables
        txtTitulo = findViewById(R.id.txtTitulo);
        txtDescripcion = findViewById(R.id.txtDescripcion);
        inputFecha = findViewById(R.id.inputFecha);
        spinnerPrioridad = findViewById(R.id.spinnerPrioridad);
        btnAplicarCambios = findViewById(R.id.btnAplicarCambios);
        btnVolver = findViewById(R.id.btnVolver);

        // Configuracion de spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, opciones);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPrioridad.setAdapter(adapter);

        // configrar calendario
        inputFecha.setOnClickListener(v -> mostrarCalendario());

        // obtener id de tarea
        idTarea = getIntent().getIntExtra("ID_TAREA", 0);

        // cargar datos de la tarea
        cargarDatosEnFormulario(idTarea);

        // boton aplicar cambios

        btnAplicarCambios.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                actualizarTarea();
            }
        });

        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        // fin oncreate
    }

    private void cargarDatosEnFormulario(int id) {
        SQLiteDatabase bd = openOrCreateDatabase("bd_tasklist", Context.MODE_PRIVATE, null);

        Cursor cursor = bd.rawQuery("SELECT * FROM tasklist WHERE id = ?", new String[]{String.valueOf(id)});

        if(cursor.moveToFirst()) {
            // ponemos los textos en los campos
            txtTitulo.setText(cursor.getString(cursor.getColumnIndexOrThrow("titulo")));
            txtDescripcion.setText(cursor.getString(cursor.getColumnIndexOrThrow("tarea")));
            inputFecha.setText(cursor.getString(cursor.getColumnIndexOrThrow("fecha")));

            String prioridadGuardada = cursor.getString(cursor.getColumnIndexOrThrow("prioridad"));
            spinnerPrioridad.setSelection(obtenerIndicePrioridad(prioridadGuardada));
        }
        cursor.close();
        bd.close();
    }

    private int obtenerIndicePrioridad(String valor) {
        for (int i = 0; i < opciones.length; i++) {
            if (opciones[i].equals(valor)) {
                return i;
            }
        }
        return 0; // Si no encuentra nada, devuelve el primero
    }

    private void actualizarTarea(){
        String titulo = txtTitulo.getText().toString();
        String tarea = txtDescripcion.getText().toString();
        String fecha = inputFecha.getText().toString();
        String prioridad = spinnerPrioridad.getSelectedItem().toString();

        if (!titulo.isEmpty() && !fecha.isEmpty()) {
            SQLiteDatabase bd = openOrCreateDatabase("bd_tasklist", Context.MODE_PRIVATE, null);

            // SENTENCIA UPDATE (Punto 5 e instrucciones finales de la prueba)
            String sql = "UPDATE tasklist SET titulo=?, tarea=?, fecha=?, prioridad=? WHERE id=?";

            // Pasamos los datos nuevos Y el ID al final
            Object[] argumentos = {titulo, tarea, fecha, prioridad, idTarea};

            try {
                bd.execSQL(sql, argumentos);
                // se informa que se actualizo correctamente
                Toast.makeText(this, "Actualizado correctamente", Toast.LENGTH_SHORT).show();

                finish();
            } catch (Exception e) {
                Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
            } finally {
                bd.close();
            }
        } else {
            Toast.makeText(this, "No dejes el título vacío", Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarCalendario() {
        // (Copia aquí el mismo código del calendario que usaste en AgregarActivity)
        Calendar cal = Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String fechaSel = String.format("%d-%02d-%02d", year, (month + 1), dayOfMonth);
            inputFecha.setText(fechaSel);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        datePicker.show();
    }
}