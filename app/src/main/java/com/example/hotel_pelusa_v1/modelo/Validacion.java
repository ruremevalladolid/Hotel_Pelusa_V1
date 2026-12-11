package com.example.hotel_pelusa_v1.modelo;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.widget.EditText;
import android.widget.*;

import com.example.hotel_pelusa_v1.R;


public class Validacion {


    public static boolean validarHabitacionObligatoria(View v,
                                                       EditText etxNumero,
                                                       TextView txtError) {
        String valor = etxNumero.getText().toString().trim();


        if (valor.isEmpty()) {
            txtError.setText("El número de habitación es obligatorio");
            txtError.setVisibility(View.VISIBLE);
            etxNumero.setError(etxNumero.getContext().getString(R.string.val_obligatorio));
            return false;
        }
        int n;
        try {
            n = Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            txtError.setText("Debe ser un número válido");
            txtError.setVisibility(View.VISIBLE);
            etxNumero.setError(etxNumero.getContext().getString(R.string.val_numero_invalido));
            return false;
        }
        if (n < 100 || n > 599) {
            txtError.setText("El número debe estar entre 100 y 599");
            txtError.setVisibility(View.VISIBLE);
            etxNumero.setError(etxNumero.getContext().getString(R.string.val_fuera_de_rango));
            return false;
        }
        txtError.setVisibility(View.GONE);
        etxNumero.setError(null);
        return true;
    }

    public static boolean validarNombre(EditText campo) {
        String texto = campo.getText().toString().trim();
        if (!texto.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]{3,}$")) {
            campo.setError(campo.getContext().getString(R.string.val_nombre_invalido));
            return false;
        } else {
            campo.setError(null);
            return true;
        }
    }

    public static boolean validarApellidos(EditText campo) {
        String texto = campo.getText().toString().trim();
        if (!texto.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]{3,}$")) {
            campo.setError(campo.getContext().getString(R.string.val_apellidos_invalidos));
            return false;
        } else {
            campo.setError(null);
            return true;
        }
    }

    public static boolean validarTelefonoNuevo(EditText campo) {
        String texto = campo.getText().toString().trim();
        if (!texto.matches("^\\d{9}$")) {
            campo.setError(campo.getContext().getString(R.string.val_telefono_invalido));
            return false;
        } else {
            campo.setError(null);
            return true;
        }
    }
    public static boolean validarPassword(View v, EditText campo) {
        String pass = campo.getText().toString().trim();
        if (pass.length() < 4) {
           campo.setError(campo.getContext().getString(R.string.val_password_corta));
           return false;
        }
        campo.setBackgroundColor(Color.TRANSPARENT);

        return true;
    }

public static boolean validarRol(EditText campo) {
    String texto = campo.getText().toString().trim();
    String[] rolesValidos = {"Recepción", "Mantenimiento", "Gerente", "Limpieza"};
    boolean valido = false;

    for (String rol : rolesValidos) {
        if (rol.equalsIgnoreCase(texto)) {
            valido = true;
            break;
        }
    }
    if (!valido) {
        campo.setError(campo.getContext().getString(R.string.val_rol_invalido));
        return false;
    }

    campo.setError(null);
    return true;
    }
    public static boolean validarEmail(View v, EditText campo) {
        String email = campo.getText().toString().trim();
        String patronEmail = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
        if (!email.matches(patronEmail) || email.isEmpty()) {
            campo.setError(campo.getContext().getString(R.string.val_email_invalido));

            return false;
        }
        campo.setError(null);
        return true;
    }
    public static boolean validarTerminos(Switch switchTerminos, Context context) {
        if (!switchTerminos.isChecked()) {
            switchTerminos.setError(context.getString(R.string.val_terminos_no_aceptados));
            return false;
        }
        switchTerminos.setError(null);
        return true;
    }

    public static boolean validarConfirmacionPassword(View v, EditText pass1, EditText pass2) {
        if (!pass1.getText().toString().equals(pass2.getText().toString())) {
            pass2.setError(pass2.getContext().getString(R.string.val_password_no_coincide));

            return false;
        }
         pass2.setError(null);

        return true;
    }
    public static void mostrarErrores(Context context, StringBuilder mensajes) {
        if (mensajes.length() == 0) return;
        new AlertDialog.Builder(context)
                .setTitle(context.getString(R.string.errores_en_formulario))
                .setMessage(mensajes.toString())
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(context.getString(R.string.aceptar), null)
                .show();
    }

}
