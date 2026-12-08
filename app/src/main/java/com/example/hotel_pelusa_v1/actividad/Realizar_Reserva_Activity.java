package com.example.hotel_pelusa_v1.actividad;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.RadioGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.modelo.Reserva;
import com.example.hotel_pelusa_v1.modelo.ValidadorReserva;
import com.example.hotel_pelusa_v1.modelo.Usuario;
import com.example.hotel_pelusa_v1.repositorio.HabitacionRepository; // Usamos el Repo Real
import com.example.hotel_pelusa_v1.repositorio.ReservaRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.radiobutton.MaterialRadioButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textview.MaterialTextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class Realizar_Reserva_Activity extends AppCompatActivity {


    private MaterialRadioButton rbSeleccionado, rbSimple, rbDoble, rbTriple,
            rb_media_pension, rb_pension_full;
    private MaterialCheckBox checkbox_spa, checkbox_parking;
    private RadioGroup radio_group, radiog_type_pension;
    private TextInputEditText  etNombreHuesped, et_apellidos;
    private TextInputEditText editFechaEntrada, editFechaSalida;
    private long fechaEntradaMs = 0;
    private MaterialTextView txt_disponibilidad_actual;
    private MaterialButton btn_confirmar_reserva, btn_volver_reserva_flat;

    private MaterialTextView txt_habitacion_asignada;
    private MaterialCardView card_habitacion_asignada;
    private MaterialAutoCompleteTextView spinnerPlanta;
    private String idHabitacionSeleccionada = null;
    private int plantaActual = 1; // Por defecto Planta 1 para el spinner !!!
    private String tipoTexto="";// Dato que me dice que tipo de habitacion selecciono el usuario!!

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_realizar_reserva);

        etNombreHuesped = findViewById(R.id.et_nombre_huesped);
        et_apellidos = findViewById(R.id.et_apellidos_huesped);

        editFechaEntrada = findViewById(R.id.edit_fecha_entrada);
        editFechaSalida = findViewById(R.id.edit_fecha_salida);

        radio_group = findViewById(R.id.radioGroupHabitacion);
        rbSimple = findViewById(R.id.rbSimple);
        rbDoble = findViewById(R.id.rbDoble);
        rbTriple = findViewById(R.id.rbTriple);
        checkbox_spa = findViewById(R.id.checkbox_spa);
        checkbox_parking = findViewById(R.id.checkbox_parking);
        radiog_type_pension = findViewById(R.id.radiog_type_pension);
        rb_media_pension = findViewById(R.id.rb_media_pension);
        rb_pension_full = findViewById(R.id.rb_pension_full);
        btn_confirmar_reserva = findViewById(R.id.btn_confirmar_reserva_flat);
        btn_volver_reserva_flat = findViewById(R.id.btn_volver_reserva_flat);
        txt_disponibilidad_actual = findViewById(R.id.txt_disponibilidad_actual);


        txt_habitacion_asignada = findViewById(R.id.txt_habitacion_asignada);
        card_habitacion_asignada = findViewById(R.id.card_habitacion_asignada);
        spinnerPlanta = findViewById(R.id.spinner_planta);
        LinearLayout linearPlanta = findViewById(R.id.linear_planta_reserva);

       // Obtengo el usuario en cuestion y muestro si es recepcionista
        Usuario usuario = Usuario.getInstance();
        if (usuario.getTipo_usuario().equalsIgnoreCase("recepcionista")) {

            etNombreHuesped.setVisibility(View.VISIBLE);
            et_apellidos.setVisibility(View.VISIBLE);

        }
        linearPlanta.setVisibility(View.VISIBLE);
        String[] plantas = {"Planta 1", "Planta 2", "Planta 3", "Planta 4", "Planta 5"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, plantas);
        spinnerPlanta.setAdapter(adapter);
        spinnerPlanta.setText("Planta 1", false); // Valor inicial

        // Carga inicial de estadísticas reales del Repositorio Habitacion
        actualizarEstadisticasPlanta(plantaActual);


        btn_volver_reserva_flat.setOnClickListener(v -> finish());

        // Selector de fecha (con restricción de 2 días)
        editFechaEntrada.setOnClickListener(v -> mostrarCalendario(editFechaEntrada));
        editFechaSalida.setOnClickListener(v -> mostrarCalendario(editFechaSalida));


        btn_confirmar_reserva.setOnClickListener(v -> confirmar_reserva(v));

        // Listener para CAMBIO DE PLANTA (Requerido para actualizar stats)

        spinnerPlanta.setOnItemClickListener((parent, view, position, id) -> {
            String seleccion = parent.getItemAtPosition(position).toString();
            // "Planta 2" -> extraemos el 2
            plantaActual = Integer.parseInt(seleccion.replace("Planta ", ""));

            actualizarEstadisticasPlanta(plantaActual);
            buscarHabitacionAutomatica(); // Recalcular asignación
        });

        // Listener pare el cambio de habitacion
        radio_group.setOnCheckedChangeListener((group, checkedId) -> {
            buscarHabitacionAutomatica();
        });
    }


    private void buscarHabitacionAutomatica() {
        int idSeleccionado = radio_group.getCheckedRadioButtonId();
        if (idSeleccionado == -1) return;

        // Traducir selección a texto para el Repo

        if (idSeleccionado == R.id.rbSimple) tipoTexto = "Simple";
        else if (idSeleccionado == R.id.rbDoble) tipoTexto = "Doble";
        else if (idSeleccionado == R.id.rbTriple) tipoTexto = "Triple";

        // Pido al repositorio la primera habitacion libre en la planta
        String idEncontrado = HabitacionRepository.buscarPrimeraLibre(plantaActual, tipoTexto);

        // ACTUALIZAR UI
        if (idEncontrado != null) {
            idHabitacionSeleccionada = idEncontrado; // Guardamos "340"
            txt_habitacion_asignada.setText("Habitación Asignada: " + idHabitacionSeleccionada);
            txt_habitacion_asignada.setTextColor(Color.parseColor("#2E7D32"));
            card_habitacion_asignada.setStrokeColor(Color.parseColor("#4CAF50"));
            btn_confirmar_reserva.setEnabled(true);
        } else {
            idHabitacionSeleccionada = null;
            txt_habitacion_asignada.setText("¡Sin disponibilidad en " + tipoTexto + "!");
            txt_habitacion_asignada.setTextColor(Color.RED);
            card_habitacion_asignada.setStrokeColor(Color.RED);
            btn_confirmar_reserva.setEnabled(false);
        }
    }

    private void actualizarEstadisticasPlanta(int planta) {
        String textoEstadisticas = HabitacionRepository.obtenerEstadisticasTexto(planta);
        txt_disponibilidad_actual.setText("Disponibilidad Planta " + planta + ":\n" + textoEstadisticas);
    }


    private void mostrarCalendario(TextInputEditText campoTexto) {

        Calendar hoy = Calendar.getInstance();

        // Por defecto fecha min 2 dias adelante
        Calendar fechaMinima = Calendar.getInstance();
        fechaMinima.add(Calendar.DAY_OF_MONTH, 2);

        // 2 Si es campo salida el min sera 1 dias adelante
        if (campoTexto == editFechaSalida) {
            String entradaTxt = editFechaEntrada.getText() != null ? editFechaEntrada.getText().toString().trim() : "";

            if (!entradaTxt.isEmpty()) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", java.util.Locale.getDefault());
                    Date fechaEntrada = sdf.parse(entradaTxt);

                    Calendar c = Calendar.getInstance();
                    c.setTime(fechaEntrada);
                    c.add(Calendar.DAY_OF_MONTH, 1); // 1 dia mas

                    fechaMinima = c;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        int anio = hoy.get(Calendar.YEAR);
        int mes = hoy.get(Calendar.MONTH);
        int dia = hoy.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dpd = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String fecha = String.format("%02d-%02d-%04d", dayOfMonth, (month + 1), year);
            campoTexto.setText(fecha);

            if (campoTexto == editFechaEntrada) {
                editFechaSalida.setText("");
            }
        }, anio, mes, dia);

        dpd.getDatePicker().setMinDate(fechaMinima.getTimeInMillis());
        dpd.show();
    }


     //metodo para obtener los servicios adicionales seleccionados
    private String[] recogerServiciosYRegimen() {
        StringBuilder serviciosStr = new StringBuilder();

        if (checkbox_spa.isChecked()) {
            serviciosStr.append("Spa");
        }

        if (checkbox_parking.isChecked()) {
            if (serviciosStr.length() > 0) serviciosStr.append(", ");
            serviciosStr.append("Parking");
        }

        if (serviciosStr.length() == 0) {
            serviciosStr.append("Sin servicios");
        }

        // Regimen 1/2 Pensión o PEnsion Completa
        String regimenStr = "Solo Alojamiento";

        if (rb_media_pension.isChecked()) {
            regimenStr = "Media Pensión";
        } else if (rb_pension_full.isChecked()) {
            regimenStr = "Pensión Completa";
        }

        return new String[] {
                serviciosStr.toString(), // posición 0
                regimenStr                // posición 1
        };
    }


    // Metodo para verificar y guardar en firebase
    private void confirmar_reserva(View v) {
        String[] servicios= new String[2];
        boolean esValido = ValidadorReserva.validarFormulario(this, v, radio_group,
                rbSimple, rbDoble, rbTriple, editFechaEntrada, editFechaSalida, etNombreHuesped, et_apellidos);

        if (!esValido) return;

        if (idHabitacionSeleccionada == null) {
            Snackbar.make(v, getString(R.string.error_sistema_sin_habitacion), Snackbar.LENGTH_LONG).show();
            return;
        }

        String fecha = editFechaEntrada.getText().toString().trim();
        String fecha_salida = editFechaSalida.getText().toString().trim();
        String nombreHuespedCompleto;
        Usuario usuario = Usuario.getInstance();

        if (usuario.getTipo_usuario().equalsIgnoreCase("recepcionista")) {
            nombreHuespedCompleto = etNombreHuesped.getText().toString().trim() + " " +
                    et_apellidos.getText().toString().trim();
        } else {
            nombreHuespedCompleto = usuario.getNombre() + " " + usuario.getApellidos();
        }

        servicios= recogerServiciosYRegimen();
        Reserva nuevaReserva = new Reserva(null, nombreHuespedCompleto, idHabitacionSeleccionada,
                fecha, fecha_salida, tipoTexto,
                servicios[0],        // servicios
                servicios[1],        // regimen
                "PENDIENTE"          // estado
        );
        btn_confirmar_reserva.setEnabled(false); // Evita el doble click
        btn_confirmar_reserva.setText("Procesando...");
        ReservaRepository.crearReserva(nuevaReserva, new ReservaRepository.ReservaCallback() {
            @Override
            public void onSuccess(String msgReserva) {
                HabitacionRepository.actualizarEstadoHabitacion(idHabitacionSeleccionada, "Reservada", fecha, nombreHuespedCompleto,
                        new HabitacionRepository.HabitacionCallback() {
                            @Override
                            public void onSuccess(String mensaje) {
                                new AlertDialog.Builder(Realizar_Reserva_Activity.this)
                                        .setTitle(getString(R.string.reserva_confirmada))
                                        .setMessage(getString(R.string.habitacion_label) + idHabitacionSeleccionada + "\n" +
                                                getString(R.string.fecha_label) + fecha + "\n" +
                                                getString(R.string.cliente_label) + nombreHuespedCompleto)
                                        .setPositiveButton(getString(R.string.aceptar), (d, w) -> finish())
                                        .setCancelable(false)
                                        .show();
                            }

                            @Override
                            public void onError(String error) {
                                btn_confirmar_reserva.setEnabled(true);
                                btn_confirmar_reserva.setText("CONFIRMAR RESERVA");
                                Snackbar.make(v, getString(R.string.error_firebase) + error, Snackbar.LENGTH_LONG).show();
                            }
                        });
            }


            @Override
            public void onError(String error) {
                // Falló al guardar la Reserva
                btn_confirmar_reserva.setEnabled(true);
                btn_confirmar_reserva.setText("CONFIRMAR RESERVA");
                Snackbar.make(v, getString(R.string.error_al_crear_reserva) + error, Snackbar.LENGTH_LONG).show();
            }
        });
    }
}