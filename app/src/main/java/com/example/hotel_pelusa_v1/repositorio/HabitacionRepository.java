package com.example.hotel_pelusa_v1.repositorio;



import androidx.annotation.NonNull;
import com.example.hotel_pelusa_v1.modelo.Habitacion;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.HashMap;
import java.util.Map;

public class HabitacionRepository {
    private static final Map<String, Habitacion> habitacionesCache = new HashMap<>();

    private static final DatabaseReference dbHabitaciones =
            FirebaseDatabase.getInstance().getReference("habitaciones");

    public interface HabitacionCallback {
        void onSuccess(String mensaje);
        void onError(String error);
    }
    public static void inicializarListener() {
        dbHabitaciones.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                habitacionesCache.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Habitacion hab = ds.getValue(Habitacion.class);
                    if (hab != null) {
                        habitacionesCache.put(ds.getKey(), hab);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    public static String validarDisponibilidad(String idHabitacion) {
        Habitacion hab = habitacionesCache.get(idHabitacion);

        if (hab == null) {
            return "Error: La habitación " + idHabitacion + " no existe.";
        }

        if (!hab.getEstado().equalsIgnoreCase("Libre")) {
            return "La habitación " + idHabitacion + " está actualmente " + hab.getEstado() + ".";
        }

        return null;
    }

    public static Habitacion getHabitacion(String idHabitacion) {
        return habitacionesCache.get(idHabitacion);
    }

    public static Map<String, Habitacion> getTodasLasHabitaciones() {
        return new HashMap<>(habitacionesCache);
    }

    public static void actualizarEstadoHabitacion(String idHabitacion, String nuevoEstado,
                                                  String fecha, String nombreCliente, HabitacionCallback callback) {

        Habitacion hab = habitacionesCache.get(idHabitacion);

        if (hab != null) {
            hab.setEstado(nuevoEstado);
            hab.setFechaReserva(fecha);
            hab.setNombreHuesped(nombreCliente);
            dbHabitaciones.child(idHabitacion).setValue(hab)
                    .addOnSuccessListener(aVoid -> callback.onSuccess("Habitación " + idHabitacion + " actualizada correctamente"))
                    .addOnFailureListener(e -> callback.onError("Error al guardar: " + e.getMessage()));
        } else {
            callback.onError("Error: La habitación " + idHabitacion + " no existe.");
        }
    }

    public static void liberarHabitacion(String idHabitacion, HabitacionCallback callback) {
        Habitacion hab = habitacionesCache.get(idHabitacion);

        if (hab != null) {
            hab.setEstado("Libre");
            hab.setFechaReserva("");
            hab.setNombreHuesped("");
            dbHabitaciones.child(idHabitacion).setValue(hab)
                    .addOnSuccessListener(aVoid -> callback.onSuccess("Habitación " + idHabitacion + " sincronizada"))
                    .addOnFailureListener(e -> callback.onError("Fallo en Firebase: " + e.getMessage()));
        } else {
            callback.onError("El numero de habitacion no es correcto");
        }
    }

    public static String obtenerEstadisticasTexto(int planta) {
        int simples = 0, dobles = 0, triples = 0;

        for (int i = 0; i < 100; i++) {
            String sufijo = (i < 10) ? "0" + i : String.valueOf(i);
            String id = planta + sufijo;
            Habitacion h = habitacionesCache.get(id);

            if (h != null && "Libre".equals(h.getEstado())) {
                if (i < 40) simples++;
                else if (i < 90) dobles++;
                else triples++;
            }
        }

        return "- Simples: " + simples + "  - Dobles: " + dobles + "  - Triples: " + triples;
    }

    public static String buscarPrimeraLibre(int planta, String tipo) {
        int inicio = 0;
        int fin = 0;

        switch (tipo) {
            case "Simple": inicio = 0; fin = 39; break;
            case "Doble":  inicio = 40; fin = 89; break;
            case "Triple": inicio = 90; fin = 99; break;
            default: return null;
        }
        for (int i = inicio; i <= fin; i++) {
            String sufijo = (i < 10) ? "0" + i : String.valueOf(i);
            String idCalculado = planta + sufijo;
            Habitacion h = habitacionesCache.get(idCalculado);
            if (h != null && "Libre".equals(h.getEstado())) {
                return idCalculado;
            }
        }
        return null;
    }
}
