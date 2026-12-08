package com.example.hotel_pelusa_v1.repositorio;



import android.util.Log;

import androidx.annotation.NonNull;
import com.example.hotel_pelusa_v1.modelo.Encuesta;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EncuestaMetricasRepository {

    private static final DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("encuestas_metricas");

    /*
    * usamos lista para acceder rapido a los datos de las encuestas!!*/
    private static final Map<String, Encuesta> metricasCache = new HashMap<>();



    /*
        Correspodiente metodo para actualizar la lista
        con cada evento!!!
* */
    public static void inicializar() {
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                metricasCache.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    // Extraemos los datos del JSON
                    String categoriaId = ds.getKey(); // Ejemplo: cat_Limpieza_Habitacion
                    String nombre = ds.child("nombre_visible").getValue(String.class);
                    Float promedio = ds.child("promedio").getValue(Float.class);
                    Integer cantidad = ds.child("cantidad_votos").getValue(Integer.class);
                    Integer opiniones = ds.child("cantidad_opiniones").getValue(Integer.class);
                    if (opiniones == null) opiniones = 0;

                    if (nombre != null && promedio != null && cantidad != null) {
                        Encuesta encuesta = new Encuesta(categoriaId, nombre, promedio, cantidad, opiniones, true);
                        metricasCache.put(categoriaId, encuesta);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Error de lectura
            }
        });
    }

    // Devuelve la lista (diccionario) con todos los datos!!!
    public static List<Encuesta> getListaMetricas() {
        return new ArrayList<>(metricasCache.values());
    }

    /*
     * Suma una valoracion nueva a la media de una categoria.
     * Va en transaccion porque hay que leer el promedio y el numero de votos actuales
     * para calcular el nuevo: si dos huespedes votan a la vez, sin transaccion uno
     * machacaria al otro.
     */
    public static void sumarVoto(String categoriaId, float nota, boolean conComentario) {
        dbRef.child(categoriaId).runTransaction(new Transaction.Handler() {

            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData datos) {

                Long votos = datos.child("cantidad_votos").getValue(Long.class);
                Double promedio = datos.child("promedio").getValue(Double.class);
                Long opiniones = datos.child("cantidad_opiniones").getValue(Long.class);

                if (votos == null) votos = 0L;
                if (promedio == null) promedio = 0.0;
                if (opiniones == null) opiniones = 0L;

                long votosNuevos = votos + 1;
                double media = ((promedio * votos) + nota) / votosNuevos;

                datos.child("cantidad_votos").setValue(votosNuevos);
                datos.child("promedio").setValue(Math.round(media * 10) / 10.0);

                if (conComentario) {
                    datos.child("cantidad_opiniones").setValue(opiniones + 1);
                }

                return Transaction.success(datos);
            }

            @Override
            public void onComplete(DatabaseError error, boolean confirmada, DataSnapshot snapshot) {
                if (error != null) {
                    Log.e("REPO_METRICAS", "No se pudo actualizar " + categoriaId + ": " + error.getMessage());
                }
            }
        });
    }
}
