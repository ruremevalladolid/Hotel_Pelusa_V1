package com.example.hotel_pelusa_v1.actividad;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.modelo.Tarea;
import com.example.hotel_pelusa_v1.adaptador.AdaptadorTarea;

import com.example.hotel_pelusa_v1.modelo.Usuario;
import com.example.hotel_pelusa_v1.repositorio.TareaRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textview.MaterialTextView;

import java.util.ArrayList;
import java.util.List;
public class GestionTareasActivity extends AppCompatActivity {

    private RecyclerView recyclerTareas;
    private MaterialTextView txtTitulo;
    private MaterialButton btnVolver;
    private AdaptadorTarea adapter; //

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gestion_tareas);
        //Defino mi recycler y le paso el LinearLayoutManager
        recyclerTareas = findViewById(R.id.recycler_tareas);
        recyclerTareas.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));

        txtTitulo = findViewById(R.id.txt_titulo_tareas);
        btnVolver = findViewById(R.id.btn_volver_tareas);

        // Obtenemos usuario logueado
        Usuario usuario = Usuario.getInstance();
        String rol = usuario.getTipo_usuario();

        List<Tarea> listaTareas = new ArrayList<>();

        if (rol.equalsIgnoreCase("Gerente")) {
            txtTitulo.setText("Tareas de mantenimiento y limpieza");
            // El gerente ve todas
            listaTareas = TareaRepository.getTodasLasTareas();

        } else if (rol.equalsIgnoreCase("Mantenimiento")) {
            txtTitulo.setText("Tareas de mantenimiento disponibles");
            // Mantenimiento ve solo las suyas
            listaTareas = TareaRepository.getTareasPorTipo("Mantenimiento");

        } else if (rol.equalsIgnoreCase("Limpieza")) {
            txtTitulo.setText("Tareas de limpieza disponibles");
            // Limpieza ve solo las suyas
            listaTareas = TareaRepository.getTareasPorTipo("Limpieza");

        } else {
            txtTitulo.setText("Sin tareas disponibles");
        }

        // Configura el Adaptador
        if (listaTareas != null && !listaTareas.isEmpty()) {
            adapter = new AdaptadorTarea(this, listaTareas, rol);
            recyclerTareas.setAdapter(adapter);
        } else {
            txtTitulo.setText(txtTitulo.getText() + "\n(No hay tareas registradas)");
            recyclerTareas.setAdapter(new AdaptadorTarea(this, new ArrayList<>(), rol));
        }

        btnVolver.setOnClickListener(v -> finish());
    }
}