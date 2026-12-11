package com.example.hotel_pelusa_v1.actividad;

import android.content.Intent;
import android.os.Bundle;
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

public class ConsultarTareasLimpieza extends AppCompatActivity {

    private RecyclerView recyclerTareas;
    private RadioGroup radioGroup;
    private MaterialRadioButton rbPendientes, rbAsignadas;
    private MaterialButton btnVolver;

    private AdaptadorTarea adapter;
    private List<Tarea> listaFiltrada = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consultar_tareas_limpieza);
        recyclerTareas = findViewById(R.id.recycler_tareas);
        recyclerTareas.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));
        radioGroup = findViewById(R.id.rg_tipo_tareas);
        rbPendientes = findViewById(R.id.rb_pendientes);
        rbAsignadas = findViewById(R.id.rb_asignadas);
        btnVolver = findViewById(R.id.btn_volver_tareas);

        actualizarLista("Pendiente");

        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_pendientes) {
                actualizarLista("Pendiente");
            } else if (checkedId == R.id.rb_asignadas) {
                actualizarLista("Asignada");
            }
        });

        btnVolver.setOnClickListener(v -> {
            Intent intent = new Intent(this, LimpiadorActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void actualizarLista(String estado) {
        listaFiltrada.clear();

        Usuario u = Usuario.getInstance();
        String nombreEmpleado = (u.getNombre() + " " + u.getApellidos()).trim();
        List<Tarea> todasLasDeLimpieza = TareaRepository.getTareasPorTipo("Limpieza");
        for (Tarea t : todasLasDeLimpieza) {
            if (t.getEstado() != null && t.getEstado().equalsIgnoreCase(estado)) {
                if (estado.equalsIgnoreCase("Asignada")) {
                    if (t.getAsignadaA() != null
                            && t.getAsignadaA().trim().equalsIgnoreCase(nombreEmpleado)) {
                        listaFiltrada.add(t);
                    }
                } else {
                    listaFiltrada.add(t);
                }
            }
        }
        adapter = new AdaptadorTarea(this, listaFiltrada, "Limpieza");
        recyclerTareas.setAdapter(adapter);
    }
}
