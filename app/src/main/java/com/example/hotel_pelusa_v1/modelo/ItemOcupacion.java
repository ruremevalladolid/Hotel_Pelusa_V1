package com.example.hotel_pelusa_v1.modelo;


public class ItemOcupacion {
    public static final int TIPO_CABECERA = 0;
    public static final int TIPO_HABITACION = 1;

    private int tipoVista;
    private String titulo;
    private Habitacion habitacion;

    private int disponibles;
    private int ocupadas;

    public ItemOcupacion(String titulo, int disponibles, int ocupadas) {
        this.tipoVista = TIPO_CABECERA;
        this.titulo = titulo;
        this.disponibles = disponibles;
        this.ocupadas = ocupadas;
    }

    public ItemOcupacion(Habitacion habitacion) {
        this.tipoVista = TIPO_HABITACION;
        this.habitacion = habitacion;
    }

    public int getTipoVista() { return tipoVista; }
    public String getTitulo() { return titulo; }
    public Habitacion getHabitacion() { return habitacion; }
    public int getDisponibles() { return disponibles; }
    public int getOcupadas() { return ocupadas; }
}