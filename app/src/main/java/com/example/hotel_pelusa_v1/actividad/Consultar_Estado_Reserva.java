package com.example.hotel_pelusa_v1.actividad;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.adaptador.AdaptadorReserva;
import com.example.hotel_pelusa_v1.modelo.Reserva;
import com.example.hotel_pelusa_v1.modelo.Usuario;
import com.example.hotel_pelusa_v1.repositorio.HabitacionRepository;
import com.example.hotel_pelusa_v1.repositorio.ReservaRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;

public class Consultar_Estado_Reserva extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AdaptadorReserva adaptador;
    private MaterialButton btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consultar_estado_reservas);


        btnVolver = findViewById(R.id.btn_volver_consultar_reservas);
        recyclerView = findViewById(R.id.lista_reservas);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        ReservaRepository.inicializar();
        cargarReservas();
        btnVolver.setOnClickListener(v -> finish());
    }

    private void cargarReservas() {
        Usuario usuario = Usuario.getInstance();
        String nombreBusqueda = usuario.getNombre() + " " + usuario.getApellidos();
        ArrayList<Reserva> listaReservas = ReservaRepository.getReservasPorCliente(nombreBusqueda);
        if (listaReservas.isEmpty()) {
            cargarDatosDePrueba(listaReservas);
        }

        adaptador = new AdaptadorReserva(listaReservas, new AdaptadorReserva.OnItemClickListener() {
            @Override
            public void onCancelarClick(Reserva reserva) {
                procesarCancelacion(reserva);
            }

            @Override
            public void onValorarClick(Reserva reserva) {
                    Intent i = new Intent(Consultar_Estado_Reserva.this, Crear_Encuesta_Satisfaccion.class);
                    startActivity(i);
                
            }
        });

        recyclerView.setAdapter(adaptador);
    }

    private void procesarCancelacion(Reserva reserva) {
        ReservaRepository.actualizarEstado(reserva.getIdReserva(), "CANCELADA", new ReservaRepository.ReservaCallback() {
            @Override
            public void onSuccess(String msg) {

                HabitacionRepository.liberarHabitacion(reserva.getHabitacion(), new HabitacionRepository.HabitacionCallback() {
                    @Override
                    public void onSuccess(String m) {
                        Snackbar.make(recyclerView, getString(R.string.reserva_cancelada_habitacion_liberada), Snackbar.LENGTH_LONG).show();
                        cargarReservas();
                    }

                    @Override
                    public void onError(String e) {
                        Snackbar.make(recyclerView, getString(R.string.cancelada_error_habitacion) + e, Snackbar.LENGTH_LONG).show();
                        cargarReservas();
                    }
                });
            }
            @Override
            public void onError(String error) {
                Snackbar.make(recyclerView, getString(R.string.error_al_cancelar) + error, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void cargarDatosDePrueba(ArrayList<Reserva> lista) {
        lista.add(new Reserva("dummy1", "Juan", "101", "12-10-2025", "15-10-2025",
                "Doble", "Spa", "Media Pensión", "CANCELADA"));

        lista.add(new Reserva("dummy3", "Juan", "205", "01-01-2024", "05-01-2024",
                "Triple", "Parking", "Pensión Completa", "COMPLETADA"));
    }
}