package com.sebas.evaluacion_unidad2_implementacion_sql_lite;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class ListarActivity extends AppCompatActivity {

    Button btnAgregarTarea;
    ListView listaTareas;
    ArrayList<String> listaVisual;
    ArrayList<Integer> listaIds;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_listar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SQLiteDatabase bd = openOrCreateDatabase("bd_tasklist", Context.MODE_PRIVATE, null);

        btnAgregarTarea = findViewById(R.id.btnAgregarTarea);
        listaTareas = findViewById(R.id.listaTareas);

        listaTareas.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                int idSeleccionado = listaIds.get(position);

                Intent intent = new Intent(ListarActivity.this, VerActivity.class);
                intent.putExtra("id_tarea", idSeleccionado);
                startActivity(intent);
            }
        });
        btnAgregarTarea.setOnClickListener(v -> {
            // redirecciona a AgregarActivity
            Intent intent = new Intent(ListarActivity.this, AgregarActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume(){
        super.onResume();
        cargarLista();
    }

    private void cargarLista() {
        listaVisual = new ArrayList<>();
        listaIds = new ArrayList<>();

        try{
            SQLiteDatabase bd = openOrCreateDatabase("bd_tasklist", Context.MODE_PRIVATE, null);

            Cursor cursor = bd.rawQuery("SELECT * FROM tasklist", null);
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                    String titulo = cursor.getString(cursor.getColumnIndexOrThrow("titulo"));
                    String fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha"));
                    String prioridad = cursor.getString(cursor.getColumnIndexOrThrow("prioridad"));

                    listaIds.add(id);

                    String info = "Titulo: " +titulo + "\n" + "Fecha: "+ fecha + "\n" + "Prioridad: " + prioridad;
                    listaVisual.add(info);
                } while (cursor.moveToNext());
            }
            cursor.close();
            bd.close();

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    listaVisual
            );
            listaTareas.setAdapter(adapter);
        } catch (Exception e){
            e.printStackTrace();
        }
    }
}