package com.example.hotel_pelusa_v1.actividad;

import android.os.Bundle;

import android.content.Intent;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.modelo.Tarea;
import com.example.hotel_pelusa_v1.adaptador.AdaptadorTarea;

import com.example.hotel_pelusa_v1.modelo.Usuario;
import com.example.hotel_pelusa_v1.repositorio.TareaRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.radiobutton.MaterialRadioButton;

import java.util.ArrayList;
import java.util.List;

public class Consultar_tareas_mantenimiento extends AppCompatActivity {

    private RecyclerView recyclerTareas;
    private RadioGroup rgFiltro;
    private MaterialRadioButton rbPendientes, rbAsignadas;
    private MaterialButton btnVolver;
    private AdaptadorTarea adapter;
    private List<Tarea> tareasFiltradas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consultar_tareas_mantenimiento);

        recyclerTareas = findViewById(R.id.recycler_tareas);
        recyclerTareas.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));

        rgFiltro = findViewById(R.id.rg_tipo_tareas);
        rbPendientes = findViewById(R.id.rb_pendientes);
        rbAsignadas = findViewById(R.id.rb_asignadas);
        btnVolver = findViewById(R.id.btn_volver_tareas);
        tareasFiltradas = new ArrayList<>();
        adapter = new AdaptadorTarea(this, tareasFiltradas, "Mantenimiento");
        recyclerTareas.setAdapter(adapter);
        actualizarLista();
        rgFiltro.setOnCheckedChangeListener((group, checkedId) -> actualizarLista());

        btnVolver.setOnClickListener(v -> {
            Intent i = new Intent(Consultar_tareas_mantenimiento.this, MantenimientoActivity.class);
            startActivity(i);
            finish();
        });
    }

    private void actualizarLista() {
        tareasFiltradas.clear();


        Usuario u = Usuario.getInstance();
        String nombreEmpleado = (u.getNombre() + " " + u.getApellidos()).trim();


        List<Tarea> todas = TareaRepository.getTareasPorTipo("Mantenimiento");


        String estadoBuscado = rbPendientes.isChecked() ? "Pendiente" : "Asignada";


        for (Tarea t : todas) {
            if (t.getEstado() != null && t.getEstado().equalsIgnoreCase(estadoBuscado)) {

                if (estadoBuscado.equalsIgnoreCase("Asignada")) {
                    if (t.getAsignadaA() != null
                            && t.getAsignadaA().trim().equalsIgnoreCase(nombreEmpleado)) {
                        tareasFiltradas.add(t);
                    }
                } else {
                    tareasFiltradas.add(t);
                }
            }
        }

        adapter.notifyDataSetChanged();
    }
}


