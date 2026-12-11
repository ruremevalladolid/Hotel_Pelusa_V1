package com.example.hotel_pelusa_v1.repositorio;



import androidx.annotation.NonNull;
import android.util.Log;

import com.example.hotel_pelusa_v1.modelo.Empleado;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class EmpleadoRepository {

    private static final List<Empleado> listaCache = new ArrayList<>();

    private static final DatabaseReference dbEmpleados =
            FirebaseDatabase.getInstance().getReference("empleados");

    public interface CallbackEscritura {
        void onResultado(boolean exito, String mensaje);
    }

    public static void inicializarListener() {
        dbEmpleados.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaCache.clear();

                for (DataSnapshot empSnapshot : snapshot.getChildren()) {
                    Empleado e = empSnapshot.getValue(Empleado.class);
                    if (e != null) {
                        e.setId(empSnapshot.getKey());
                        listaCache.add(e);
                    }
                }
                Log.d("REPO", "Datos actualizados. Total empleados: " + listaCache.size());

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("REPO", "Error escuchando Firebase: " + error.getMessage());
            }
        });
    }

    public static List<Empleado> getListaLocal() {
        return new ArrayList<>(listaCache);
    }

    public static Empleado getEmpleadoPorId(String id) {
        for (Empleado e : listaCache) {
            if (e.getId().equals(id)) return e;
        }
        return null;
    }

      public static void guardarEmpleado(Empleado e, CallbackEscritura callback) {
        DatabaseReference ref;

        if (e.getId() == null || e.getId().isEmpty()) {
            ref = dbEmpleados.push();
        } else {
            ref = dbEmpleados.child(e.getId());
        }

        ref.setValue(e)
                .addOnSuccessListener(unused -> {
                    if(callback != null) callback.onResultado(true, "Guardado correctamente");
                })
                .addOnFailureListener(error -> {
                    if(callback != null) callback.onResultado(false, error.getMessage());
                });
    }

    public static void eliminarEmpleado(String idEmpleado, CallbackEscritura callback) {
        dbEmpleados.child(idEmpleado).removeValue()
                .addOnSuccessListener(unused -> {
                    if(callback != null) callback.onResultado(true, "Eliminado");
                })
                .addOnFailureListener(e -> {
                    if(callback != null) callback.onResultado(false, e.getMessage());
                });
    }

    public static String[] getNombresPorRol(String rol) {
        String nombres_total = "";

        for (Empleado e : listaCache) {
            if (e.getRol().equalsIgnoreCase(rol)) {
                nombres_total += e.getNombre() + " " + e.getApellidos() + ";";
            }
        }
        String[] nombres = nombres_total.split(";");
        return nombres;
    }
}
