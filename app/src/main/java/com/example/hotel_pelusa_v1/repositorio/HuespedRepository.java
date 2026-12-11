package com.example.hotel_pelusa_v1.repositorio;




import android.util.Log;
import androidx.annotation.NonNull;

import com.example.hotel_pelusa_v1.modelo.Huesped;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class HuespedRepository {

    private static final List<Huesped> listaHuespedesCache = new ArrayList<>();

    public interface HuespedCallback {
        void onSuccess(String mensaje);
        void onError(String error);
    }

    private static final DatabaseReference dbHuespedes =
            FirebaseDatabase.getInstance().getReference("huespedes");

    public static void inicializarListener() {
        dbHuespedes.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaHuespedesCache.clear();
                for (DataSnapshot doc : snapshot.getChildren()) {
                    Huesped h = doc.getValue(Huesped.class);
                    if (h != null) {
                        h.setId(doc.getKey());
                        listaHuespedesCache.add(h);
                    }
                }
                Log.d("REPO_HUESPED", "Huéspedes sincronizados: " + listaHuespedesCache.size());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("REPO_HUESPED", "Error en Firebase: " + error.getMessage());
            }
        });
    }

    public static List<Huesped> getTodosLosHuespedes() {
        return new ArrayList<>(listaHuespedesCache);
    }

    public static List<Huesped> getHuespedesActivos() {
        List<Huesped> resultado = new ArrayList<>();
        for (Huesped h : listaHuespedesCache) {
            if (h.isCheckInActivo()) {
                resultado.add(h);
            }
        }
        return resultado;
    }

    public static Huesped buscarHuespedActivo(String nombre, String apellidos) {
        for (Huesped h : listaHuespedesCache) {

            if (h.getNombre().equalsIgnoreCase(nombre) &&
                    h.getApellidos().equalsIgnoreCase(apellidos) &&
                    h.isCheckInActivo()) {
                return h;
            }
        }
        return null;
    }
    public static Huesped getHuespedPorHabitacion(String numHabitacion) {
        for (Huesped h : listaHuespedesCache) {
            if (h.getHabitacion().equals(numHabitacion) && h.isCheckInActivo()) {
                return h;
            }
        }
        return null;
    }


    public static void realizarCheckOut(String idHuesped, HuespedCallback callback) {
        dbHuespedes.child(idHuesped).child("checkInActivo").setValue(false)
                .addOnSuccessListener(v -> callback.onSuccess("Check-Out realizado con éxito"))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public static void crearHuesped(Huesped huesped, HuespedCallback callback) {
        dbHuespedes.push().setValue(huesped)
                .addOnSuccessListener(v -> callback.onSuccess("Huésped registrado correctamente"))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public static Huesped buscarHuespedPorNombre(String nombre, String apellidos) {
        for (Huesped h : listaHuespedesCache) {
            if (h.esMismoPersona(nombre, apellidos)) {
                return h;
            }
        }
        return null;
    }
}
