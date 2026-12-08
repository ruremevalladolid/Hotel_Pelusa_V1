package com.example.hotel_pelusa_v1.actividad;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.repositorio.EmpleadoRepository;
import com.example.hotel_pelusa_v1.repositorio.EncuestaMetricasRepository;
import com.example.hotel_pelusa_v1.repositorio.HabitacionRepository;
import com.example.hotel_pelusa_v1.repositorio.HuespedRepository;
import com.example.hotel_pelusa_v1.repositorio.ReservaRepository;
import com.example.hotel_pelusa_v1.repositorio.TareaRepository;
import com.example.hotel_pelusa_v1.repositorio.UsuarioRepository;

public class Presentacion extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_presentacion);

        animar_entrada();
        iniciar_repositorios();
        // Espera 3 segundos y luego abre la segunda actividad
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(Presentacion.this, Pantalla_Inicio.class);
                startActivity(intent);
                overridePendingTransition(R.anim.fundido_entrada, R.anim.fundido_salida);
                finish(); // para que no vuelva al splash si el usuario pulsa atrás
            }
        }, 4000); // 4000 ms = 4 segundos (da margen a que carguen las cachés de Firebase)
    }

    /*El titulo aparece primero y el texto de carga un poco despues*/
    private void animar_entrada() {
        Animation entradaTitulo = AnimationUtils.loadAnimation(this, R.anim.entrada_suave);
        findViewById(R.id.titulo_splash).startAnimation(entradaTitulo);

        Animation entradaTexto = AnimationUtils.loadAnimation(this, R.anim.entrada_suave);
        entradaTexto.setStartOffset(300);
        findViewById(R.id.texto_carga_splash).startAnimation(entradaTexto);
    }
    /*Carga inicial de todos los repositorios  que tengo en Firebase */
    private void iniciar_repositorios(){
        EmpleadoRepository.inicializarListener();
        UsuarioRepository.inicializarListener();
        TareaRepository.inicializarListener();
        HuespedRepository.inicializarListener();
        HabitacionRepository.inicializarListener();
        ReservaRepository.inicializar();
        EncuestaMetricasRepository.inicializar();
    }
}