package com.example.hotel_pelusa_v1.actividad;

import static com.example.hotel_pelusa_v1.modelo.Validacion.validarHabitacionObligatoria;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.modelo.Huesped;
import com.example.hotel_pelusa_v1.modelo.Tarea;
import com.example.hotel_pelusa_v1.modelo.Usuario;
import com.example.hotel_pelusa_v1.repositorio.HabitacionRepository;
import com.example.hotel_pelusa_v1.repositorio.HuespedRepository;
import com.example.hotel_pelusa_v1.repositorio.TareaRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textview.MaterialTextView;

public class Solicitar_Tarea extends AppCompatActivity {

    private TextInputEditText etx_numero_room;
    private MaterialTextView txt_error_habitacion;
    private RadioGroup radioGroupTarea, radioGroupTipoTarea;

    private MaterialAutoCompleteTextView spinnerZona, spinnerPasillo, spinnerPlanta;
    private MaterialButton btnEnviar, btnVolver;
    private String  habitacionAsignada="";

    private static final String[] pasillos = {"Norte", "Sur", "Este", "Oeste"};
    private static final String[] zonasLimpieza = {"Salón", "Dormitorio", "Baño", "General"};
    private static final String[] zonasMantenimiento = {"Salón", "Dormitorio", "Baño"};
    private static final String[] plantas = {"1", "2", "3", "4", "5"};

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_solicitar_tarea);
        spinnerPlanta = findViewById(R.id.spinnerPlanta);
        radioGroupTarea = findViewById(R.id.radioGroupTarea);
        radioGroupTipoTarea = findViewById(R.id.radioGroupTipoTarea);
        etx_numero_room = findViewById(R.id.etx_numero_room);
        txt_error_habitacion = findViewById(R.id.txt_error_habitacion);
        spinnerZona = findViewById(R.id.spinnerZona);
        spinnerPasillo = findViewById(R.id.spinnerPasillo);
        btnEnviar = findViewById(R.id.btn_enviar_solicitud);
        btnVolver = findViewById(R.id.btn_volver);


        configurarSpinner(spinnerPasillo, pasillos);
        spinnerPasillo.setText(pasillos[0], false);

        configurarSpinner(spinnerPlanta, plantas);
        spinnerPlanta.setText(plantas[0], false);

        configurarSpinner(spinnerZona, zonasLimpieza);
        spinnerZona.setText(zonasLimpieza[0], false);

        radioGroupTarea.setOnCheckedChangeListener((group, checkedId) -> {
            spinner_zona(checkedId);
        });

        radioGroupTipoTarea.setOnCheckedChangeListener((group, checkedId) -> {
            visibilidad_hab_pasillo(checkedId);
        });

        btnEnviar.setOnClickListener(v -> enviarSolicitud(v));

        btnVolver.setOnClickListener(v -> finish());
    }

    private void configurarSpinner(MaterialAutoCompleteTextView spinner, String[] datos) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, datos);
        spinner.setAdapter(adapter);
    }

    private void visibilidad_hab_pasillo(int checkedId) {
        boolean esPasillo = (checkedId == R.id.rb_pasillo);

        if (esPasillo) {
            findViewById(R.id.linear_spinner_pasillo).setVisibility(View.VISIBLE);
            findViewById(R.id.linear_spinner_planta).setVisibility(View.VISIBLE);
            findViewById(R.id.txt_no_habitacion).setVisibility(View.GONE);
            etx_numero_room.setVisibility(View.GONE);
            txt_error_habitacion.setVisibility(View.GONE);
            findViewById(R.id.linear_spinner_zona).setVisibility(View.GONE);
        } else {
            findViewById(R.id.txt_no_habitacion).setVisibility(View.VISIBLE);
            etx_numero_room.setVisibility(View.VISIBLE);
            findViewById(R.id.linear_spinner_zona).setVisibility(View.VISIBLE);
            findViewById(R.id.linear_spinner_pasillo).setVisibility(View.GONE);
            findViewById(R.id.linear_spinner_planta).setVisibility(View.GONE);
        }
    }

    private void spinner_zona(int checkedId) {
        if (checkedId == R.id.rb_limpieza) {
            configurarSpinner(spinnerZona, zonasLimpieza);
            spinnerZona.setText(zonasLimpieza[0], false);
        } else if (checkedId == R.id.rb_mmto) {
            configurarSpinner(spinnerZona, zonasMantenimiento);
            spinnerZona.setText(zonasMantenimiento[0], false);
        }
    }

    private void realizarAutoCheckIn(Usuario usuario,  String habitacionAsignada) {

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd-MM-yyyy");
        String fechaHoy = sdf.format(new java.util.Date());

        Huesped nuevoHuesped = new Huesped( usuario.getNombre(), usuario.getApellidos(),
                usuario.getTelefono(), habitacionAsignada,fechaHoy);

        HuespedRepository.crearHuesped(nuevoHuesped, new HuespedRepository.HuespedCallback() {
            @Override
            public void onSuccess(String mensaje) {

            }

            @Override
            public void onError(String error) {

            }
        });

    }
    private void enviarSolicitud(View v) {
        String tipoServicio = (radioGroupTarea.getCheckedRadioButtonId() == R.id.rb_limpieza) ? "Limpieza" : "Mantenimiento";
        String tipoUbicacion = "";
        String plantaFinal = "";
        String habitacionFinal = "";
        String zonaFinal = "";
        Usuario usuario = Usuario.getInstance();
        Huesped huespedExistente = HuespedRepository.buscarHuespedActivo( usuario.getNombre(),
                usuario.getApellidos());

        if (radioGroupTipoTarea.getCheckedRadioButtonId() == R.id.rb_pasillo) {
            tipoUbicacion = "Pasillo";
            plantaFinal = spinnerPlanta.getText().toString();
            zonaFinal = spinnerPasillo.getText().toString();
            habitacionFinal = "";
            habitacionAsignada= HabitacionRepository.buscarPrimeraLibre( Integer.parseInt(plantaFinal)
                    , "Doble");
        } else {
            tipoUbicacion = "Habitacion";
            habitacionFinal = etx_numero_room.getText().toString().trim();
            habitacionAsignada= habitacionFinal;
            if (!validarHabitacionObligatoria(v,etx_numero_room,txt_error_habitacion) ) {
                return;
            } else {
                txt_error_habitacion.setVisibility(View.GONE);
            }

            plantaFinal = String.valueOf(habitacionFinal.charAt(0));
            zonaFinal = spinnerZona.getText().toString();
        }

        Tarea nueva = new Tarea(tipoServicio, tipoUbicacion,plantaFinal, habitacionFinal,zonaFinal);

        btnEnviar.setEnabled(false);

        TareaRepository.crearTarea(nueva, new TareaRepository.TareaCallback() {
            @Override
            public void onSuccess(String mensaje) {
                Snackbar.make(v, mensaje, Snackbar.LENGTH_SHORT).show();
                etx_numero_room.setText("");
                btnEnviar.setEnabled(true);
                if (huespedExistente == null) {
                    realizarAutoCheckIn(usuario, habitacionAsignada);
                }
            }

            @Override
            public void onError(String error) {
                Snackbar.make(v, getString(R.string.error_prefijo) + error, Snackbar.LENGTH_LONG).show();
                btnEnviar.setEnabled(true);
            }
        });
    }
}