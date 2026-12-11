package com.example.hotel_pelusa_v1.modelo;

import java.io.Serializable;

public class Huesped implements Serializable {
    private String id;
    private String nombre;
    private String apellidos;
    private String telefono;
    private String habitacion;
    private String fechaEntrada;
    private boolean checkInActivo;

    public Huesped(String nombre, String apellidos, String telefono, String habitacion, String fechaEntrada) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.habitacion = habitacion;
        this.fechaEntrada = fechaEntrada;
        this.checkInActivo = true;
    }
    public Huesped(String nombre, String apellidos, String telefono, String habitacion, boolean checkInActivo) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.habitacion = habitacion;
        this.checkInActivo = true;
    }

    public Huesped() {
    }

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public String getFechaEntrada() { return fechaEntrada; }

    public void setFechaEntrada(String fechaEntrada) {
        this.fechaEntrada = fechaEntrada;
    }

    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public String getTelefono() { return telefono; }
    public String getHabitacion() { return habitacion; }
    public boolean isCheckInActivo() { return checkInActivo; }

    public void setCheckInActivo(boolean activo) { this.checkInActivo = activo; }

    public String getEstado() {
        return checkInActivo ? "Hospedado" : "Check-Out";
    }
    public void registrarSalida() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd-MM-yyyy");
        String fechaHoy = sdf.format(new java.util.Date());

        if (this.fechaEntrada != null && !this.fechaEntrada.contains("|")) {
            this.fechaEntrada = this.fechaEntrada + "|" + fechaHoy;
        }

        this.checkInActivo = false;
    }
    public long[] obtenerRangoFechasEnMilisegundos() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd-MM-yyyy");
        long inicio = 0;
        long fin = System.currentTimeMillis();

        try {
            if (fechaEntrada != null) {
                if (fechaEntrada.contains("|")) {
                    String[] partes = fechaEntrada.split("\\|");
                    inicio = sdf.parse(partes[0]).getTime();
                    fin = sdf.parse(partes[1]).getTime();
                } else {
                    inicio = sdf.parse(fechaEntrada).getTime();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new long[]{inicio, fin};
    }

    public boolean esMismoPersona(String nombreHuesped, String apellidosHuesped) {

        boolean nombreCoincide = this.nombre.trim().equalsIgnoreCase(nombreHuesped.trim());
        boolean apellidoCoincide = this.apellidos.trim().equalsIgnoreCase(apellidosHuesped.trim());

        return nombreCoincide && apellidoCoincide;
    }
}


