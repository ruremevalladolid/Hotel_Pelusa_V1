package com.example.hotel_pelusa_v1.actividad;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.adaptador.AdaptadorEncuestaResumen;
import com.example.hotel_pelusa_v1.modelo.Encuesta;
import com.example.hotel_pelusa_v1.modelo.Usuario;
import com.example.hotel_pelusa_v1.repositorio.EncuestaMetricasRepository;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class Consultar_Encuesta_Satisfaccion extends AppCompatActivity {
    private RecyclerView recycler;
    MaterialButton btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_consultar_encuestas_satisfaccion);

        recycler = findViewById(R.id.lista_encuestas);
        btnVolver = findViewById(R.id.btn_volver);

        recycler.setLayoutManager(new LinearLayoutManager(this));

        Usuario usuario = Usuario.getInstance();
        String tipoUser = (usuario.getTipo_usuario() != null) ? usuario.getTipo_usuario().toLowerCase() : "gerente";
        EncuestaMetricasRepository.inicializar();

            List<Encuesta> encuestasReales = EncuestaMetricasRepository.getListaMetricas();

                List<Encuesta> encuestasFiltradas = new ArrayList<>();

                for (Encuesta e : encuestasReales) {
                    boolean esVisible = true;
                    String nombreCategoria = e.getCategoria().toLowerCase();

                    switch (tipoUser) {
                        case "limpieza":
                            if (!nombreCategoria.contains("limpieza")) esVisible = false;
                            break;

                        case "mantenimiento":
                            if (!nombreCategoria.contains("mantenimiento")) esVisible = false;
                            break;

                        case "recepcionista":

                            if (!nombreCategoria.contains("recepción") && !nombreCategoria.contains("recepcion")) esVisible = false;
                            break;

                        case "gerente":
                            esVisible = true;
                            break;

                        default:
                            esVisible = true;
                            break;
                    }

                    if (esVisible) {
                        encuestasFiltradas.add(e);
                    }
                }

                AdaptadorEncuestaResumen adapter = new AdaptadorEncuestaResumen(encuestasFiltradas, new AdaptadorEncuestaResumen.OnEncuestaClickListener() {
                    @Override
                    public void onEncuestaClick(Encuesta encuesta) {
                        Intent intent = new Intent(Consultar_Encuesta_Satisfaccion.this, DetalleEncuestaActivity.class);
                        intent.putExtra("ID_CAT", encuesta.getId());
                        intent.putExtra("NOMBRE_CAT", encuesta.getCategoria());

                        startActivity(intent);

                    }
                });

                recycler.setAdapter(adapter);

                btnVolver.setOnClickListener(v -> finish());
            }


    }

