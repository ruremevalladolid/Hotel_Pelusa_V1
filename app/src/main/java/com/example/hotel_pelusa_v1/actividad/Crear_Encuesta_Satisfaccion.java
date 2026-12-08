package com.example.hotel_pelusa_v1.actividad;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.RatingBar;

import androidx.appcompat.app.AppCompatActivity;

import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.repositorio.EncuestaMetricasRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class Crear_Encuesta_Satisfaccion extends AppCompatActivity {

    // Variables de UI
    private RatingBar rbHab, rbPlanta, rbVest, rbPerLimp, rbPerMant, rbRecep, rbServMant;
    private EditText etHab, etPlanta, etVest, etPerLimp, etPerMant, etRecep, etServMant;

    // Base de datos
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crear_encuesta_satisfaccion);

        mDatabase = FirebaseDatabase.getInstance().getReference("encuestas_detalle");

        inicializarVistas();

        MaterialButton btnEnviar = findViewById(R.id.btn_enviar_encuesta);
        MaterialButton btnVolver = findViewById(R.id.btn_volver_encuesta);

        btnEnviar.setOnClickListener(v -> enviarEncuesta());
        btnVolver.setOnClickListener(v -> finish());
    }

    private void avisar(int idTexto) {
        Snackbar.make(findViewById(android.R.id.content), getString(idTexto), Snackbar.LENGTH_LONG).show();
    }

    private void inicializarVistas() {

        rbHab = findViewById(R.id.rating_habitacion);
        rbPlanta = findViewById(R.id.rating_planta);
        rbVest = findViewById(R.id.rating_vestibulo);
        rbPerLimp = findViewById(R.id.rating_personal_limpieza);
        rbRecep = findViewById(R.id.rating_recepcion);
        rbPerMant = findViewById(R.id.rating_personal_mantenimiento);
        rbServMant = findViewById(R.id.rating_servicio_mantenimiento);
        etHab = findViewById(R.id.edit_comentario_habitacion);
        etPlanta = findViewById(R.id.edit_comentario_planta);
        etVest = findViewById(R.id.edit_comentario_vestibulo);
        etPerLimp = findViewById(R.id.edit_comentario_personal_limpieza);
        etPerMant = findViewById(R.id.edit_comentario_personal_mantenimiento);
        etRecep = findViewById(R.id.edit_comentario_recepcion);
        etServMant = findViewById(R.id.edit_comentario_servicio_mantenimiento);
    }

    private void enviarEncuesta() {

        // Las 7 categorías son obligatorias
        if (rbHab.getRating() == 0 || rbPlanta.getRating() == 0 || rbVest.getRating() == 0 ||
                rbPerLimp.getRating() == 0 || rbPerMant.getRating() == 0 || rbRecep.getRating() == 0 ||
                rbServMant.getRating() == 0) {
            avisar(R.string.valorar_todas_categorias);
            return;
        }

        // Prepara los datos
        Map<String, Object> datos = new HashMap<>();

        // Datos generales
        datos.put("idReserva", "reserva_" + System.currentTimeMillis());
        datos.put("fecha", System.currentTimeMillis());

        // Categorías fijas
        datos.put("cat_Limpieza_Habitacion_nota", rbHab.getRating());
        datos.put("cat_Limpieza_Habitacion_comentario", etHab.getText().toString());

        datos.put("cat_Limpieza_Planta_nota", rbPlanta.getRating());
        datos.put("cat_Limpieza_Planta_comentario", etPlanta.getText().toString());

        datos.put("cat_Limpieza_Vestibulo_nota", rbVest.getRating());
        datos.put("cat_Limpieza_Vestibulo_comentario", etVest.getText().toString());

        datos.put("cat_Atencion_Personal_Limpieza_nota", rbPerLimp.getRating());
        datos.put("cat_Atencion_Personal_Limpieza_comentario", etPerLimp.getText().toString());

        datos.put("cat_Atencion_Personal_Mantenimiento_nota", rbPerMant.getRating());
        datos.put("cat_Atencion_Personal_Mantenimiento_comentario", etPerMant.getText().toString());

        datos.put("cat_Atencion_en_Recepcion_nota", rbRecep.getRating());
        datos.put("cat_Atencion_en_Recepcion_comentario", etRecep.getText().toString());

        datos.put("cat_Servicio_de_Mantenimiento_nota", rbServMant.getRating());
        datos.put("cat_Servicio_de_Mantenimiento_comentario", etServMant.getText().toString());

        // Enviar a Firebase
        mDatabase.push().setValue(datos)
                .addOnSuccessListener(aVoid -> {
                    actualizarMetricas();
                    avisar(R.string.encuesta_enviada_correctamente);
                    finish();
                })
                .addOnFailureListener(e -> avisar(R.string.error_al_enviar));
    }

    /*La encuesta se guarda en "encuestas_detalle", pero el gerente lee las medias de
    cada categoría y las guarda en "encuestas_metricas". Sin esto, votar no cambiaria nada de lo que se ve.*/
    private void actualizarMetricas() {
        sumarVoto("cat_Limpieza_Habitacion", rbHab, etHab);
        sumarVoto("cat_Limpieza_Planta", rbPlanta, etPlanta);
        sumarVoto("cat_Limpieza_Vestibulo", rbVest, etVest);
        sumarVoto("cat_Atencion_Personal_Limpieza", rbPerLimp, etPerLimp);
        sumarVoto("cat_Atencion_Personal_Mantenimiento", rbPerMant, etPerMant);
        sumarVoto("cat_Atencion_en_Recepcion", rbRecep, etRecep);
        sumarVoto("cat_Servicio_de_Mantenimiento", rbServMant, etServMant);
    }

    private void sumarVoto(String categoria, RatingBar valoracion, EditText comentario) {
        boolean hayComentario = !comentario.getText().toString().trim().isEmpty();
        EncuestaMetricasRepository.sumarVoto(categoria, valoracion.getRating(), hayComentario);
    }
}