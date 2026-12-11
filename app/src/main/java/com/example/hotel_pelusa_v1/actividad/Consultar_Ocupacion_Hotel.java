package com.example.hotel_pelusa_v1.actividad;



import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.hotel_pelusa_v1.R;
import com.example.hotel_pelusa_v1.adaptador.AdaptadorOcupacion;
import com.example.hotel_pelusa_v1.modelo.Habitacion;
import com.example.hotel_pelusa_v1.modelo.ItemOcupacion;
import com.example.hotel_pelusa_v1.modelo.Usuario;
import com.example.hotel_pelusa_v1.repositorio.HabitacionRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textview.MaterialTextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Consultar_Ocupacion_Hotel extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AdaptadorOcupacion adapter;

    private MaterialTextView txtOcupacionTotal;
    private int contadorOcupadas = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consultar_ocupacion_hotel);

        recyclerView = findViewById(R.id.recyclerOcupacion);
        txtOcupacionTotal = findViewById(R.id.txt_ocupacion_total);
        MaterialButton btnVolver = findViewById(R.id.btn_volver_ocupacion);

        List<ItemOcupacion> listaFinal = generarListaProcesada();
        Usuario u = Usuario.getInstance();
        String rol= u.getTipo_usuario();
        adapter = new AdaptadorOcupacion(listaFinal, new AdaptadorOcupacion.OnHabitacionClickListener() {
            @Override
            public void onHabitacionClick(Habitacion hab) {
                if (!hab.getEstado().equals("Libre")) {
                    mostrarDetalleHabitacion(hab);
                }else if( hab.getEstado().equals("Libre") && rol.equalsIgnoreCase("Recepcionista")){
                    Intent intent = new Intent(Consultar_Ocupacion_Hotel.this, CheckInActivity.class);
                    Integer valor_hab= Integer.parseInt(hab.getNumero());
                    String sufijo = (valor_hab < 10) ? "0" + valor_hab : valor_hab+"";
                    sufijo = hab.getPlanta()+sufijo;

                    intent.putExtra("EXTRA_HABITACION", sufijo);
                    startActivity(intent);
                }
            }
        });

        GridLayoutManager layoutManager = new GridLayoutManager(this, 5);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return adapter.esCabecera(position) ? 5 : 1;
            }
        });

        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
        txtOcupacionTotal.setText("Ocupación total: " + contadorOcupadas + " / 500 habitaciones");

        btnVolver.setOnClickListener(v -> finish());
    }

    private List<ItemOcupacion> generarListaProcesada() {
        List<ItemOcupacion> lista = new ArrayList<>();
        Map<String, Habitacion> mapa = HabitacionRepository.getTodasLasHabitaciones();
        contadorOcupadas = 0;

        for (int p = 1; p <= 5; p++) {
            agregarSeccion(lista, mapa, p, "SIMPLES", 0, 39);
            agregarSeccion(lista, mapa, p, "DOBLES", 40, 89);
            agregarSeccion(lista, mapa, p, "TRIPLES", 90, 99);
        }
        return lista;
    }

    private void mostrarDetalleHabitacion(Habitacion hab) {

        StringBuilder mensaje = new StringBuilder();
        mensaje.append("Estado: ").append(hab.getEstado());

        if (hab.getNombreHuesped() != null && !hab.getNombreHuesped().isEmpty()) {
            mensaje.append("\nHuésped: ").append(hab.getNombreHuesped());
        }

        if (hab.getEstado().equals("Reservada") && !hab.getFechaReserva().isEmpty()) {
            mensaje.append("\nFecha Entrada: ").append(hab.getFechaReserva());
        }

        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.habitacion_numero_titulo) + hab.getNumero())
                .setMessage(mensaje.toString())
                .setPositiveButton(getString(R.string.cerrar), null)
                .show();
    }
    private void agregarSeccion(List<ItemOcupacion> lista, Map<String, Habitacion> mapa, int planta, String tipo, int inicio, int fin) {
        int dispSeccion = 0;
        int ocupSeccion = 0;
        List<ItemOcupacion> temporalHabitaciones = new ArrayList<>();

        for (int i = inicio; i <= fin; i++) {
            String id = String.valueOf((planta * 100) + i);
            Habitacion hab = mapa.get(id);

            if (hab != null) {
                temporalHabitaciones.add(new ItemOcupacion(hab));
                if (hab.getEstado().equals("Libre")) {
                    dispSeccion++;
                } else if (hab.getEstado().equals("Ocupada")) {
                    ocupSeccion++;
                    contadorOcupadas++;
                }
            }
        }

        lista.add(new ItemOcupacion("PLANTA " + planta + " - " + tipo, dispSeccion, ocupSeccion));

        lista.addAll(temporalHabitaciones);
    }
}