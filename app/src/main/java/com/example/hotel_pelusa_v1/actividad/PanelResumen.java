package com.example.hotel_pelusa_v1.actividad;

import com.example.hotel_pelusa_v1.modelo.Encuesta;
import com.example.hotel_pelusa_v1.modelo.Habitacion;
import com.example.hotel_pelusa_v1.modelo.Tarea;
import com.example.hotel_pelusa_v1.modelo.Usuario;
import com.example.hotel_pelusa_v1.repositorio.EmpleadoRepository;
import com.example.hotel_pelusa_v1.repositorio.EncuestaMetricasRepository;
import com.example.hotel_pelusa_v1.repositorio.HabitacionRepository;
import com.example.hotel_pelusa_v1.repositorio.HuespedRepository;
import com.example.hotel_pelusa_v1.repositorio.ReservaRepository;
import com.example.hotel_pelusa_v1.repositorio.TareaRepository;

import java.util.List;
import java.util.Locale;
import java.util.Map;


public class PanelResumen {

    private static final String ESTADO_LIBRE = "Libre";
    private static final String ESTADO_PENDIENTE = "Pendiente";

    public static String ocupacion() {
        Map<String, Habitacion> habitaciones = HabitacionRepository.getTodasLasHabitaciones();
        int ocupadas = 0;
        for (Habitacion h : habitaciones.values()) {
            if (h.getEstado() != null && !ESTADO_LIBRE.equals(h.getEstado())) ocupadas++;
        }
        return ocupadas + "/" + habitaciones.size();
    }

    public static int habitacionesLibres() {
        int libres = 0;
        for (Habitacion h : HabitacionRepository.getTodasLasHabitaciones().values()) {
            if (ESTADO_LIBRE.equals(h.getEstado())) libres++;
        }
        return libres;
    }

    public static int huespedesAlojados() {
        return HuespedRepository.getHuespedesActivos().size();
    }

    public static int tareasPendientes() {
        int pendientes = 0;
        for (Tarea t : TareaRepository.getTodasLasTareas()) {
            if (ESTADO_PENDIENTE.equals(t.getEstado())) pendientes++;
        }
        return pendientes;
    }

    public static int tareasPendientesDe(String tipoServicio) {
        int pendientes = 0;
        for (Tarea t : TareaRepository.getTareasPorTipo(tipoServicio)) {
            if (ESTADO_PENDIENTE.equals(t.getEstado())) pendientes++;
        }
        return pendientes;
    }

    public static int misTareas() {
        String yo = nombreCompletoSesion();
        if (yo.isEmpty()) return 0;

        int mias = 0;
        for (Tarea t : TareaRepository.getTodasLasTareas()) {
            if (yo.equals(t.getAsignadaA())) mias++;
        }
        return mias;
    }

    public static int misReservas() {
        String yo = nombreCompletoSesion();
        if (yo.isEmpty()) return 0;
        return ReservaRepository.getReservasPorCliente(yo).size();
    }

    public static int totalEmpleados() {
        return EmpleadoRepository.getListaLocal().size();
    }


    public static String mediaEncuestas() {
        List<Encuesta> metricas = EncuestaMetricasRepository.getListaMetricas();
        if (metricas.isEmpty()) return "-";

        float suma = 0;
        for (Encuesta e : metricas) suma += e.getPromedio();
        return String.format(Locale.getDefault(), "%.1f", suma / metricas.size());
    }


    private static String nombreCompletoSesion() {
        Usuario u = Usuario.getInstance();
        String nombre = u.getNombre() == null ? "" : u.getNombre();
        String apellidos = u.getApellidos() == null ? "" : u.getApellidos();
        return (nombre + " " + apellidos).trim();
    }
}
