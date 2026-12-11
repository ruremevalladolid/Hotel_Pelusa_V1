package com.example.hotel_pelusa_v1.actividad;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.adaptador.AdaptadorHuesped;
import com.example.hotel_pelusa_v1.modelo.Huesped;
import com.example.hotel_pelusa_v1.repositorio.HuespedRepository;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class ConsultarHuespedesActivity extends AppCompatActivity {
    private AdaptadorHuesped adapter;
    private RecyclerView rc_huespedes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consultar_huespedes);
        rc_huespedes = findViewById(R.id.rc_huespedes);
        MaterialButton btnVolver = findViewById(R.id.btn_volver_listado);
        rc_huespedes.setLayoutManager(new LinearLayoutManager(this));
        List<Huesped> listaHuespedes = HuespedRepository.getTodosLosHuespedes();
        adapter = new AdaptadorHuesped(this, listaHuespedes);
        rc_huespedes.setAdapter(adapter);
        btnVolver.setOnClickListener(v -> finish());
    }
}
