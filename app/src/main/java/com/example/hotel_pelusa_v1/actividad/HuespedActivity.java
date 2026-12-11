package com.example.hotel_pelusa_v1.actividad;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.modelo.Usuario;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;

public class HuespedActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_huesped_menu);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);
        CabeceraMenu.pintar(navigationView);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        configurarTarjetas();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_perfil) {
            Intent i = new Intent(this, Consultar_Editar_Perfil.class);
            startActivity(i);

        } else if (id == R.id.nav_add_reservas) {
            Intent i = new Intent(this, Realizar_Reserva_Activity.class);
            startActivity(i);

        } else if (id == R.id.nav_check_status_realizadas) {
            Intent i = new Intent(this, Consultar_Estado_Reserva.class);
            startActivity(i);

        } else if (id == R.id.nav_tareas_adicionales) {
            Intent i = new Intent(this, Solicitar_Tarea.class);
            startActivity(i);

        } else if (id == R.id.nav_realizar_encuestas_al_hotel) {

            Intent i = new Intent(this, Crear_Encuesta_Satisfaccion.class);

            startActivity(i);

        } else if (id == R.id.nav_logout) {
            Usuario.setInstance(null);
            Snackbar.make(drawerLayout, getString(R.string.sesion_cerrada_correctamente), Snackbar.LENGTH_SHORT).show();

            Intent i = new Intent(this, Pantalla_Inicio.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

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

    private void pintarResumen() {
        ((TextView) findViewById(R.id.txt_card_mis_reservas)).setText(String.valueOf(PanelResumen.misReservas()));
        ((TextView) findViewById(R.id.txt_card_nueva_reserva)).setText("+");
    }

    private void configurarTarjetas() {
        findViewById(R.id.card_mis_reservas).setOnClickListener(v ->
                startActivity(new Intent(this, Consultar_Estado_Reserva.class)));

        findViewById(R.id.card_nueva_reserva).setOnClickListener(v ->
                startActivity(new Intent(this, Realizar_Reserva_Activity.class)));
    }
}
