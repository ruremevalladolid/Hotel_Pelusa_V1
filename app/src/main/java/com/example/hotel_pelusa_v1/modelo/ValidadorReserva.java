package com.example.hotel_pelusa_v1.modelo;

import android.content.Context;
import com.example.hotel_pelusa_v1.R;
import android.graphics.Color;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;

/*
* Con esta clase validamos todos los campos
* de reserva que son muchisimos
* como es algo tan particular lo hacemos de una sola vez
* */
public class ValidadorReserva {

    public static boolean validarFormulario(
            Context context,
            View v,
            RadioGroup radioGroupHabitacion,
            RadioButton rbSimple,
            RadioButton rbDoble,
            RadioButton rbTriple,
            EditText editFecha,
            EditText editFecha_out,
            EditText etNombre,
            EditText etApellidos) {

        int errores = 0;
        StringBuilder mensajes = new StringBuilder();

        // Paso 1: Validar tipo de habitación
        int idSeleccionado = radioGroupHabitacion.getCheckedRadioButtonId();
        if (idSeleccionado == -1) {
            errores++;
            mensajes.append(context.getString(R.string.val_tipo_habitacion_requerido));
            rbSimple.setTextColor(Color.RED);
            rbDoble.setTextColor(Color.RED);
            rbTriple.setTextColor(Color.RED);
        } else {
            rbSimple.setTextColor(Color.BLACK);
            rbDoble.setTextColor(Color.BLACK);
            rbTriple.setTextColor(Color.BLACK);
        }

        // Paso 2: Validar fecha entrada
        String fecha = editFecha.getText().toString().trim();
        if (fecha.isEmpty()) {
            errores++;
            mensajes.append(context.getString(R.string.val_fecha_entrada_vacia));
            editFecha.setError(context.getString(R.string.val_campo_obligatorio));
        } else {
            editFecha.setError(null);
        }
        // Paso 2.1: Validar fecha entrada
        String fecha_salida = editFecha_out.getText().toString().trim();
        if (fecha_salida.isEmpty()) {
            errores++;
            mensajes.append(context.getString(R.string.val_fecha_salida_vacia));
            editFecha_out.setError(context.getString(R.string.val_campo_obligatorio));
        } else {
            editFecha_out.setError(null);
        }

        // Paso 3: Validar nombre y apellidos (solo para recepcionista)
        if (Usuario.getInstance().getTipo_usuario().equalsIgnoreCase("recepcionista")) {

            String nombre = etNombre.getText().toString().trim();
            String apellidos = etApellidos.getText().toString().trim();
            String patron = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]{3,}$";

            boolean nombreValido = nombre.matches(patron);
            boolean apellidosValidos = apellidos.matches(patron);

            if (!nombreValido) {
                errores++;
                mensajes.append(context.getString(R.string.val_nombre_invalido_msg));
                etNombre.setError(context.getString(R.string.val_nombre_invalido_detalle));
            } else {
                etNombre.setError(null);
            }

            if (!apellidosValidos) {
                errores++;
                mensajes.append(context.getString(R.string.val_apellidos_invalidos_msg));
                etApellidos.setError(context.getString(R.string.val_apellidos_invalidos_detalle));
            } else {
                etApellidos.setError(null);
            }
        }

        // Paso 4: Mostrar errores si existen usando el metodp de clase Validaciones
        if (errores > 0 ) {
            Validacion.mostrarErrores(context, mensajes);
            return false;
        }

        return true;
    }
}
