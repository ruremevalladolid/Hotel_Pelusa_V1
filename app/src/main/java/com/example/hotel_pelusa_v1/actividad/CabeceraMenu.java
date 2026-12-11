package com.example.hotel_pelusa_v1.actividad;

import android.view.View;
import android.widget.TextView;

import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.modelo.Usuario;
import com.google.android.material.navigation.NavigationView;

public class CabeceraMenu {

    public static void pintar(NavigationView navigationView) {

        View cabecera = navigationView.getHeaderView(0);
        if (cabecera == null) return;

        Usuario u = Usuario.getInstance();

        String nombre = u.getNombre() == null ? "" : u.getNombre();
        String apellidos = u.getApellidos() == null ? "" : u.getApellidos();
        String nombreCompleto = (nombre + " " + apellidos).trim();

        if (nombreCompleto.isEmpty()) {
            nombreCompleto = u.getEmail() == null ? "" : u.getEmail();
        }

        TextView txtUsuario = cabecera.findViewById(R.id.txt_header_usuario);
        txtUsuario.setText(nombreCompleto);

        TextView txtRol = cabecera.findViewById(R.id.txt_header_rol);
        txtRol.setText(conMayusculaInicial(u.getTipo_usuario()));
    }

    private static String conMayusculaInicial(String texto) {
        if (texto == null || texto.isEmpty()) return "";
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }
}
