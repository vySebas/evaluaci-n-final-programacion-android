package com.sebas.evaluacion_unidad2_implementacion_sql_lite;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// FIREBASE: Imports necesarios
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;

public class ListarActivity extends AppCompatActivity {

    Button btnAgregarTarea;
    ListView listaTareas;
    ArrayList<String> listaVisual;

    // FIREBASE: El ID en Firebase es un String, no un Integer
    ArrayList<String> listaIds;

    // FIREBASE: Instancia de la BD
    FirebaseFirestore db;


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

        // FIREBASE: Inicializar
        db = FirebaseFirestore.getInstance();

        btnAgregarTarea = findViewById(R.id.btnAgregarTarea);
        listaTareas = findViewById(R.id.listaTareas);

        listaTareas.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String idSeleccionado = listaIds.get(position);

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
        listaIds = new ArrayList<>(); // Ahora es ArrayList<String>

        // FIREBASE: Petición a la colección "tasklist"
        db.collection("tasklist")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            // Si la conexión fue exitosa, recorremos los documentos
                            for (QueryDocumentSnapshot document : task.getResult()) {

                                // 1. Obtener el ID del documento (String)
                                String id = document.getId();

                                // 2. Obtener los datos del mapa
                                // Usamos getString porque guardamos todo como texto en AgregarActivity
                                String titulo = document.getString("titulo");
                                String fecha = document.getString("fecha");
                                String prioridad = document.getString("prioridad");

                                // 3. Llenar las listas
                                listaIds.add(id);

                                String info = "Titulo: " + titulo + "\n" + "Fecha: "+ fecha + "\n" + "Prioridad: " + prioridad;
                                listaVisual.add(info);
                            }

                            // 4. Crear y asignar el adaptador AQUÍ (dentro del listener)
                            // Porque esto ocurre "después" de que internet responda
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    ListarActivity.this,
                                    android.R.layout.simple_list_item_1,
                                    listaVisual
                            );
                            listaTareas.setAdapter(adapter);

                        } else {
                            // Si falla la conexión
                            Toast.makeText(ListarActivity.this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}