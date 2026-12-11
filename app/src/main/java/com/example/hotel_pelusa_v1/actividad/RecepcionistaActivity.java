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


public class RecepcionistaActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_recepcionista_menu);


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
            Intent i = new Intent(RecepcionistaActivity.this, Consultar_Editar_Perfil.class);
            startActivity(i);

        } else if (id == R.id.nav_ocupacion) {
            Intent i = new Intent(RecepcionistaActivity.this, Consultar_Ocupacion_Hotel.class);
            startActivity(i);

        } else if (id == R.id.nav_huespedes) {
            Intent i = new Intent(RecepcionistaActivity.this, ConsultarHuespedesActivity.class);
            startActivity(i);

        } else if (id == R.id.nav_reservas) {

            Intent i = new Intent(RecepcionistaActivity.this, Realizar_Reserva_Activity.class);
            startActivity(i);

        } else if (id == R.id.nav_encuestas) {
            Intent i = new Intent(RecepcionistaActivity.this, Consultar_Encuesta_Satisfaccion.class);
            startActivity(i);

        } else if (id == R.id.nav_check_out) {
            Intent i = new Intent(RecepcionistaActivity.this, GestionEntradasSalidasActivity.class);
            startActivity(i);

        } else if (id == R.id.nav_check_in) {
            Intent i = new Intent(RecepcionistaActivity.this, Consultar_Ocupacion_Hotel.class);
            startActivity(i);

        } else if (id == R.id.nav_logout) {
            Usuario.setInstance(null);

            Snackbar.make(drawerLayout, getString(R.string.sesion_cerrada_correctamente), Snackbar.LENGTH_SHORT).show();

            Intent i = new Intent(RecepcionistaActivity.this, Pantalla_Inicio.class);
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
        ((TextView) findViewById(R.id.txt_card_ocupacion)).setText(PanelResumen.ocupacion());
        ((TextView) findViewById(R.id.txt_card_libres)).setText(String.valueOf(PanelResumen.habitacionesLibres()));
        ((TextView) findViewById(R.id.txt_card_huespedes)).setText(String.valueOf(PanelResumen.huespedesAlojados()));
        ((TextView) findViewById(R.id.txt_card_encuestas)).setText(PanelResumen.mediaEncuestas());
    }

    private void configurarTarjetas() {
        findViewById(R.id.card_ocupacion).setOnClickListener(v ->
                startActivity(new Intent(this, Consultar_Ocupacion_Hotel.class)));

        findViewById(R.id.card_libres).setOnClickListener(v ->
                startActivity(new Intent(this, Consultar_Ocupacion_Hotel.class)));

        findViewById(R.id.card_huespedes).setOnClickListener(v ->
                startActivity(new Intent(this, ConsultarHuespedesActivity.class)));

        findViewById(R.id.card_encuestas).setOnClickListener(v ->
                startActivity(new Intent(this, Consultar_Encuesta_Satisfaccion.class)));
    }
}
