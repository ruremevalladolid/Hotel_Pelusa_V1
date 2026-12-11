package com.example.hotel_pelusa_v1.actividad;


import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.adaptador.AdaptadorDetalleVoto;
import com.example.hotel_pelusa_v1.modelo.DetalleVoto;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class DetalleEncuestaActivity extends AppCompatActivity {

    private RecyclerView recycler;
    private TextView txtTitulo;
    private MaterialButton btnVolver;
    private String idCategoria;
    private String nombreCategoria;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_encuesta);

        idCategoria = getIntent().getStringExtra("ID_CAT");
        nombreCategoria = getIntent().getStringExtra("NOMBRE_CAT");
        recycler = findViewById(R.id.lista_comentarios);
        txtTitulo = findViewById(R.id.titulo_detalle);
        btnVolver = findViewById(R.id.btn_volver_detalle);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        txtTitulo.setText("Detalles: " + nombreCategoria);
        cargarDatosDeFirebase();

        btnVolver.setOnClickListener(v -> finish());
    }

    private void cargarDatosDeFirebase() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("encuestas_detalle");

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<DetalleVoto> listaVotos = new ArrayList<>();

                for (DataSnapshot registro : snapshot.getChildren()) {
                    String keyNota = idCategoria + "_nota";
                    String keyComentario = idCategoria + "_comentario";
                    Float nota = registro.child(keyNota).getValue(Float.class);
                    String comentario = registro.child(keyComentario).getValue(String.class);
                    Long fecha = registro.child("fecha").getValue(Long.class);

                    if (nota != null && fecha != null && nota > 0) {

                        if (comentario == null) comentario = "";

                        listaVotos.add(new DetalleVoto(nota, comentario, fecha));
                    }
                }

                Collections.sort(listaVotos, new Comparator<DetalleVoto>() {
                    @Override
                    public int compare(DetalleVoto o1, DetalleVoto o2) {
                        return Long.compare(o2.getFecha(), o1.getFecha());
                    }
                });

                if (listaVotos.isEmpty()) {
                    Toast.makeText(DetalleEncuestaActivity.this, "No hay votos registrados para esta categoría", Toast.LENGTH_SHORT).show();
                }

                AdaptadorDetalleVoto adapter = new AdaptadorDetalleVoto(listaVotos);
                recycler.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DetalleEncuestaActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
            }
        });
    }
}