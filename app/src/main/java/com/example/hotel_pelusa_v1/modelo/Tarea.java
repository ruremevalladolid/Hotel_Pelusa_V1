package com.example.hotel_pelusa_v1.modelo;

public class Tarea {
    private String id;
    private String tipoServicio;
    private String tipoUbicacion;
    private String planta;
    private String numeroHabitacion;
    private String zona;
    private String estado;
    private String asignadaA;
    private long timestamp;


    public Tarea() {
    }


    public Tarea(String tipoServicio, String tipoUbicacion, String planta, String numeroHabitacion, String zona) {
        this.tipoServicio = tipoServicio;
        this.tipoUbicacion = tipoUbicacion;
        this.planta = planta;
        this.numeroHabitacion = numeroHabitacion;
        this.zona = zona;


        this.estado = "Pendiente";
        this.asignadaA = "Sin asignar";
        this.timestamp = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTipoServicio() { return tipoServicio; }
    public void setTipoServicio(String tipoServicio) { this.tipoServicio = tipoServicio; }

    public String getTipoUbicacion() { return tipoUbicacion; }
    public void setTipoUbicacion(String tipoUbicacion) { this.tipoUbicacion = tipoUbicacion; }

    public String getPlanta() { return planta; }
    public void setPlanta(String planta) { this.planta = planta; }

    public String getNumeroHabitacion() { return numeroHabitacion; }
    public void setNumeroHabitacion(String numeroHabitacion) { this.numeroHabitacion = numeroHabitacion; }

    public String getZona() { return zona; }
    public void setZona(String zona) { this.zona = zona; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getAsignadaA() { return asignadaA; }
    public void setAsignadaA(String asignadaA) { this.asignadaA = asignadaA; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getResumenUbicacion() {
        if (tipoUbicacion.equalsIgnoreCase("Pasillo")) {
            return "Planta " + planta + " - Pasillo " + zona;
        } else {
            return "Habitación " + numeroHabitacion + " (" + zona + ")";
        }
    }
}
