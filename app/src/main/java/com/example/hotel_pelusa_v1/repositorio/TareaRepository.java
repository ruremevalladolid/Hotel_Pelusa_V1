package com.example.hotel_pelusa_v1.repositorio;




import android.util.Log;
import androidx.annotation.NonNull;

import com.example.hotel_pelusa_v1.modelo.Tarea;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TareaRepository {

    private static final List<Tarea> listaTareasCache = new ArrayList<>();
    private static final DatabaseReference dbTareas =
            FirebaseDatabase.getInstance().getReference("tareas");
    public interface TareaCallback {
        void onSuccess(String mensaje);
        void onError(String error);
    }

    public static void inicializarListener() {
        dbTareas.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaTareasCache.clear();
                for (DataSnapshot doc : snapshot.getChildren()) {
                    Tarea t = doc.getValue(Tarea.class);
                    if (t != null) {
                        t.setId(doc.getKey());
                        listaTareasCache.add(t);
                    }
                }
                Log.d("REPO_TAREA", "Tareas cargadas: " + listaTareasCache.size());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("REPO_TAREA", "Error: " + error.getMessage());
            }
        });
    }

    public static List<Tarea> getTareasPorTipo(String tipoServicio) {
        List<Tarea> resultado = new ArrayList<>();
        for (Tarea t : listaTareasCache) {
            if (t.getTipoServicio().equalsIgnoreCase(tipoServicio)) {
                resultado.add(t);
            }
        }
        return resultado;
    }
    public static List<Tarea> getTodasLasTareas() {
        return new ArrayList<>(listaTareasCache);
    }

    public static boolean puedeAutoAsignarse(String nombreEmpleado, String tipoTarea) {
        int limite,contador = 0;
        limite= (tipoTarea.equalsIgnoreCase("Limpieza"))? 4:3;
        for (Tarea t : listaTareasCache) {
            if (t.getAsignadaA() != null
                    && t.getAsignadaA().equalsIgnoreCase(nombreEmpleado)
                    && "Asignada".equalsIgnoreCase(t.getEstado())) {
                contador++;
            }
        }
        return contador < limite;
    }
    public static void crearTarea(Tarea tarea, TareaCallback callback) {
        dbTareas.push().setValue(tarea)
                .addOnSuccessListener(v -> callback.onSuccess("Solicitud enviada"))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public static void asignarTarea(String idTarea, String nombreEmpleado, TareaCallback callback) {
        Map<String, Object> update = new HashMap<>();
        update.put("estado", "Asignada");
        update.put("asignadaA", nombreEmpleado);

        dbTareas.child(idTarea).updateChildren(update)
                .addOnSuccessListener(v -> callback.onSuccess("Tarea asignada a " + nombreEmpleado))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }
}