package com.example.hotel_pelusa_v1.actividad;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.view.MenuItem; // Import necesario para el menú
import androidx.annotation.NonNull; // Import necesario
import androidx.appcompat.app.ActionBarDrawerToggle; // Import para la hamburguesa
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // Import para la barra superior
import androidx.core.view.GravityCompat; // Import para cerrar el cajón
import androidx.drawerlayout.widget.DrawerLayout; // Import del layout principal

import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.modelo.Usuario;
import com.google.android.material.navigation.NavigationView; // Import del menú lateral
import com.google.android.material.snackbar.Snackbar;

// Implementamos el listener para escuchar los clics del menú lateral
public class GerenteActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_gerente_menu);

        // 1. Configuro el  Toolbar (Barra superior)
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // 2. Inicializo el menú lateral (Drawer)
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);



        //  Pongo a la escucha el menu
        navigationView.setNavigationItemSelectedListener(this);

        // Cabecera del menu con el usuario de la sesion
        CabeceraMenu.pintar(navigationView);

        // 4. Configuro el menu hambuergesa
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        configurarTarjetas();
    }

    /**
     * Todos los botones anteriores trasladados al lateral
     */
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_perfil) {
            // Logica anterior del btn_consultar_perfil
            Intent i = new Intent(GerenteActivity.this, Consultar_Editar_Perfil.class);
            startActivity(i);

        } else if (id == R.id.nav_ocupacion) {
            // Logica anterior del btn_consultar_ocupacion
            Intent i = new Intent(GerenteActivity.this, Consultar_Ocupacion_Hotel.class);
            startActivity(i);

        } else if (id == R.id.nav_huespedes) {
            // Logica anterior del btn_consultar_listado_huspedes
            Intent i = new Intent(GerenteActivity.this, ConsultarHuespedesActivity.class);
            startActivity(i);

        } else if (id == R.id.nav_tareas) {
            // Logica anterior del btn_consultar_tareas_pdtes
            Intent i = new Intent(GerenteActivity.this, GestionTareasActivity.class);
            startActivity(i);

        } else if (id == R.id.nav_encuestas) {
            // Logica anterior del btn_consultar_encuestas_gerente
            Intent i = new Intent(GerenteActivity.this, Consultar_Encuesta_Satisfaccion.class);
            startActivity(i);

        } else if (id == R.id.nav_empleados) {
            // Logica anterior del btn_consultar_listado_empleados
            Intent i = new Intent(GerenteActivity.this, GestionEmpleadosActivity.class);
            startActivity(i);

        } else if (id == R.id.nav_logout) {
            // Logica anterior del  boton_cerrar_sesion !!
            Usuario.setInstance(null); // limpio lo que tenga el usuario


            Snackbar.make(drawerLayout, getString(R.string.sesion_cerrada_correctamente), Snackbar.LENGTH_SHORT).show();

            Intent i = new Intent(GerenteActivity.this, Pantalla_Inicio.class);
            // limpio lo que exista en el historial de las activities, para q cdo comience este todo en cero!!
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        }

        //  Ciera el menu deslizante despues de haberlo pulsado sar
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    // Gestion del boton cerrar sesion !!
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        pintarResumen();
    }

    /*Las cifras salen de las caches de los repositorios, asi que se recalculan
    * cada vez que se vuelve al panel y no solo al crearlo*/
    private void pintarResumen() {
        ((TextView) findViewById(R.id.txt_card_ocupacion)).setText(PanelResumen.ocupacion());
        ((TextView) findViewById(R.id.txt_card_tareas)).setText(String.valueOf(PanelResumen.tareasPendientes()));
        ((TextView) findViewById(R.id.txt_card_empleados)).setText(String.valueOf(PanelResumen.totalEmpleados()));
        ((TextView) findViewById(R.id.txt_card_encuestas)).setText(PanelResumen.mediaEncuestas());
    }

    /*Cada tarjeta lleva a la misma pantalla que su opcion del menu lateral*/
    private void configurarTarjetas() {
        findViewById(R.id.card_ocupacion).setOnClickListener(v ->
                startActivity(new Intent(this, Consultar_Ocupacion_Hotel.class)));

        findViewById(R.id.card_tareas).setOnClickListener(v ->
                startActivity(new Intent(this, GestionTareasActivity.class)));

        findViewById(R.id.card_empleados).setOnClickListener(v ->
                startActivity(new Intent(this, GestionEmpleadosActivity.class)));

        findViewById(R.id.card_encuestas).setOnClickListener(v ->
                startActivity(new Intent(this, Consultar_Encuesta_Satisfaccion.class)));
    }
}
